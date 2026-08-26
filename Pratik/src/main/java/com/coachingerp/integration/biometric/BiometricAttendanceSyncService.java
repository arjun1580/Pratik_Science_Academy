package com.coachingerp.integration.biometric;

import com.coachingerp.attendance.AttendanceService;
import com.coachingerp.config.BiometricAttendanceProperties;
import com.coachingerp.entity.BiometricSyncState;
import com.coachingerp.entity.Student;
import com.coachingerp.repository.BiometricSyncStateRepository;
import com.coachingerp.repository.StudentRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.biometric", name = "enabled", havingValue = "true")
public class BiometricAttendanceSyncService {

    private static final String CURSOR_KEY = "biometric.lastProcessedDeviceLogId";

    @Qualifier("biometricJdbcTemplate")
    private final JdbcTemplate biometricJdbcTemplate;
    private final BiometricAttendanceProperties properties;
    private final StudentRepository studentRepository;
    private final AttendanceService attendanceService;
    private final BiometricSyncStateRepository syncStateRepository;

    @Scheduled(fixedDelayString = "${app.biometric.poll-interval}", timeUnit = TimeUnit.SECONDS)
    public void syncNewBiometricPunches() {
        if (!properties.isEnabled()) {
            return;
        }

        long lastProcessedId = readLastProcessedId();
        List<Long> pendingIds = biometricJdbcTemplate.queryForList(
                "select top (" + properties.getBatchSize() + ") DevicelogID from " + properties.getTableName()
                        + " where DevicelogID > ? order by DevicelogID desc",
                Long.class,
                lastProcessedId
        );

        if (pendingIds.isEmpty()) {
            return;
        }
        long newestProcessedId = lastProcessedId;
        for (Long deviceLogId : pendingIds) {
            BiometricPunchRow row = fetchRow(deviceLogId);
            if (row == null) {
                continue;
            }
            newestProcessedId = Math.max(newestProcessedId, row.DevicelogID());
            processRow(row);
        }
        writeLastProcessedId(newestProcessedId);
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void reconcileTodayBiometricPunches() {
        if (!properties.isEnabled()) {
            return;
        }

        LocalDate today = LocalDate.now();
        List<BiometricPunchRow> todaysRows = biometricJdbcTemplate.query(
                "select DevicelogID, AttendanceID, PunchDate, PunchTime from " + properties.getTableName()
                        + " where cast(PunchDate as date) = ? order by DevicelogID asc",
                this::mapRow,
                java.sql.Date.valueOf(today)
        );

        if (todaysRows.isEmpty()) {
            return;
        }

        long newestProcessedId = readLastProcessedId();
        for (BiometricPunchRow row : todaysRows) {
            newestProcessedId = Math.max(newestProcessedId, row.DevicelogID());
            if (!StringUtils.hasText(row.AttendanceID())) {
                log.warn("Skipping biometric row {} because attendance_id is blank", row.DevicelogID());
                continue;
            }

            Student student = studentRepository.findByAttendanceId(row.AttendanceID()).orElse(null);
            if (student == null) {
                log.warn("Skipping biometric row {} because no student matched attendance_id={}", row.DevicelogID(), row.AttendanceID());
                continue;
            }

            LocalDateTime punchTime = resolvePunchTime(row);
            attendanceService.recordBiometricPunch(student, punchTime);
            log.info("Reconciled biometric punch devicelogid={} attendanceId={} punchTime={}",
                    row.DevicelogID(), row.AttendanceID(), punchTime);
        }
        writeLastProcessedId(newestProcessedId);
    }

    private BiometricPunchRow fetchRow(long deviceLogId) {
        List<BiometricPunchRow> rows = biometricJdbcTemplate.query(
                "select DevicelogID, AttendanceID, PunchDate, PunchTime from " + properties.getTableName()
                        + " where DevicelogID = ?",
                this::mapRow,
                deviceLogId
        );
        if (rows.isEmpty()) {
            log.warn("Skipping biometric row {} because it could not be reloaded", deviceLogId);
            return null;
        }
        return rows.get(0);
    }

    private void processRow(BiometricPunchRow row) {
        if (!StringUtils.hasText(row.AttendanceID())) {
            log.warn("Skipping biometric row {} because attendance_id is blank", row.DevicelogID());
            return;
        }
        Student student = studentRepository.findByAttendanceId(row.AttendanceID()).orElse(null);
        if (student == null) {
            log.warn("Skipping biometric row {} because no student matched attendance_id={}", row.DevicelogID(), row.AttendanceID());
            return;
        }
        LocalDateTime punchTime = resolvePunchTime(row);
        attendanceService.recordBiometricPunch(student, punchTime);
        log.info("Processed biometric punch devicelogid={} attendanceId={} punchTime={}", row.DevicelogID(), row.AttendanceID(), punchTime);
    }

    private LocalDateTime resolvePunchTime(BiometricPunchRow row) {
        if (row.PunchDate() == null) {
            return LocalDateTime.now();
        }
        if (row.PunchTime() == null) {
            return row.PunchDate().atStartOfDay();
        }
        return LocalDateTime.of(row.PunchDate(), row.PunchTime());
    }

    private BiometricPunchRow mapRow(ResultSet resultSet, int rowNum) throws SQLException {
        return new BiometricPunchRow(
                resultSet.getLong("DevicelogID"),
                resultSet.getString("AttendanceID"),
                resultSet.getDate("PunchDate") == null ? null : resultSet.getDate("PunchDate").toLocalDate(),
                resultSet.getTime("PunchTime") == null ? null : resultSet.getTime("PunchTime").toLocalTime()
        );
    }

    private long readLastProcessedId() {
        return syncStateRepository.findByStateKey(CURSOR_KEY)
                .map(state -> parseLongSafely(state.getStateValue()))
                .orElse(0L);
    }

    @Transactional
    protected void writeLastProcessedId(long value) {
        BiometricSyncState state = syncStateRepository.findByStateKey(CURSOR_KEY)
                .orElseGet(() -> {
                    BiometricSyncState created = new BiometricSyncState();
                    created.setStateKey(CURSOR_KEY);
                    return created;
                });
        state.setStateValue(String.valueOf(value));
        syncStateRepository.save(state);
    }

    private long parseLongSafely(String value) {
        try {
            return Long.parseLong(value);
        } catch (Exception exception) {
            log.warn("Invalid biometric cursor value '{}', resetting to 0", value);
            return 0L;
        }
    }

    private record BiometricPunchRow(long DevicelogID, String AttendanceID, java.time.LocalDate PunchDate, java.time.LocalTime PunchTime) {
    }
}
