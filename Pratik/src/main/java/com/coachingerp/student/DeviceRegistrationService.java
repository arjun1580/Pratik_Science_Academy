package com.coachingerp.student;

import com.coachingerp.entity.Student;
import com.coachingerp.entity.StudentPushToken;
import com.coachingerp.repository.StudentPushTokenRepository;
import com.coachingerp.service.EntityLookupService;
import com.coachingerp.student.dto.PushTokenRegisterRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceRegistrationService {

    private final StudentPushTokenRepository tokenRepository;
    private final EntityLookupService lookupService;

    @Transactional
    public void register(Long userId, PushTokenRegisterRequest request) {
        Student student = lookupService.studentByUserId(userId);
        String normalizedToken = request.token().trim();
        StudentPushToken token = tokenRepository.findByStudentId(student.getId())
                .orElseGet(() -> tokenRepository.findByFcmToken(normalizedToken).orElseGet(StudentPushToken::new));
        token.setStudent(student);
        token.setFcmToken(normalizedToken);
        tokenRepository.save(token);
        log.info("push token registered for studentId={} requestStudentId={}", student.getId(), request.studentId());
    }
}
