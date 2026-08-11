package com.coachingerp.announcement;

import com.coachingerp.announcement.dto.AnnouncementRequest;
import com.coachingerp.announcement.dto.AnnouncementBroadcastResponse;
import com.coachingerp.announcement.dto.AnnouncementResponse;
import com.coachingerp.announcement.dto.BroadcastAnnouncementRequest;
import com.coachingerp.entity.AudienceType;
import com.coachingerp.entity.Announcement;
import com.coachingerp.entity.Role;
import com.coachingerp.entity.Student;
import com.coachingerp.entity.StudentPushToken;
import com.coachingerp.notification.FirebaseNotificationService;
import com.coachingerp.repository.AnnouncementRepository;
import com.coachingerp.repository.StudentDeviceTokenRepository;
import com.coachingerp.repository.StudentPushTokenRepository;
import com.coachingerp.repository.StudentRepository;
import com.coachingerp.repository.UserRepository;
import com.coachingerp.service.EntityLookupService;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository;
    private final StudentDeviceTokenRepository tokenRepository;
    private final StudentPushTokenRepository pushTokenRepository;
    private final StudentRepository studentRepository;
    private final EntityLookupService lookupService;
    private final FirebaseNotificationService notificationService;

    @Transactional
    public AnnouncementResponse create(Long userId, AnnouncementRequest request) {
        Announcement announcement = new Announcement();
        announcement.setTitle(request.title());
        announcement.setMessage(request.message());
        announcement.setAudienceType(AudienceType.ALL);
        announcement.setAudienceId(0L);
        announcement.setCreatedBy(lookupService.user(userId));
        Announcement saved = announcementRepository.save(announcement);
        notificationService.sendAnnouncementNotification(
                userRepository.findByRoleAndActiveTrue(Role.STUDENT).stream()
                        .flatMap(user -> tokenRepository.findByStudentId(user.getStudent().getId()).stream())
                        .toList(),
                saved.getTitle(),
                saved.getMessage()
        );
        return toResponse(saved);
    }

    @Transactional
    public AnnouncementResponse sendToStudents(Long userId, AnnouncementRequest request) {
        return create(userId, request);
    }

    @Transactional
    public AnnouncementBroadcastResponse broadcast(Long createdByUserId, BroadcastAnnouncementRequest request) {
        Announcement announcement = new Announcement();
        announcement.setTitle(request.title());
        announcement.setMessage(request.message());
        announcement.setAudienceType(request.audienceType());
        announcement.setAudienceId(request.audienceId());
        announcement.setCreatedBy(lookupService.user(createdByUserId));
        Announcement saved = announcementRepository.save(announcement);

        List<Student> recipients = resolveRecipients(request.audienceType(), request.audienceId());
        List<Long> studentIds = recipients.stream().map(Student::getId).toList();
        List<StudentPushToken> tokens = pushTokenRepository.findByStudentIdIn(studentIds);
        FirebaseNotificationService.MulticastDispatchResult dispatchResult =
                notificationService.sendAnnouncementMulticast(tokens, saved.getTitle(), saved.getMessage(), saved.getId());
        if (!dispatchResult.invalidTokens().isEmpty()) {
            pushTokenRepository.deleteByFcmTokenIn(dispatchResult.invalidTokens());
        }
        log.info("announcement broadcast saved id={} audienceType={} audienceId={} sentCount={} invalidTokens={}",
                saved.getId(), request.audienceType(), request.audienceId(), dispatchResult.successCount(),
                dispatchResult.invalidTokens().size());
        return new AnnouncementBroadcastResponse(saved.getId(), dispatchResult.successCount());
    }

    @Transactional
    public AnnouncementResponse update(Long id, AnnouncementRequest request) {
        Announcement announcement = announcementRepository.findById(id).orElseThrow();
        announcement.setTitle(request.title());
        announcement.setMessage(request.message());
        return toResponse(announcement);
    }

    @Transactional
    public void delete(Long id) {
        announcementRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<AnnouncementResponse> list(Pageable pageable) {
        return announcementRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<AnnouncementResponse> listForStudent(Long userId, Pageable pageable) {
        Student student = lookupService.studentByUserId(userId);
        return announcementRepository.findVisibleToStudent(
                        Set.of(AudienceType.ALL),
                        AudienceType.STUDENT,
                        student.getId(),
                        AudienceType.BATCH,
                        student.getBatch().getId(),
                        pageable)
                .map(this::toResponse);
    }

    private AnnouncementResponse toResponse(Announcement announcement) {
        return new AnnouncementResponse(
                announcement.getId(),
                announcement.getTitle(),
                announcement.getMessage(),
                announcement.getCreatedBy().getId(),
                announcement.getCreatedAt()
        );
    }

    private List<Student> resolveRecipients(AudienceType audienceType, Long audienceId) {
        return switch (audienceType) {
            case STUDENT -> List.of(lookupService.student(audienceId));
            case BATCH -> studentRepository.findByBatchId(audienceId).stream()
                    .filter(student -> student.getUser().isActive())
                    .toList();
            case ALL -> studentRepository.findAll().stream()
                    .filter(student -> student.getUser().isActive())
                    .toList();
        };
    }
}
