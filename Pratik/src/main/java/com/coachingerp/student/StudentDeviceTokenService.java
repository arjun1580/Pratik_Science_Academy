package com.coachingerp.student;

import com.coachingerp.entity.Student;
import com.coachingerp.entity.StudentDeviceToken;
import com.coachingerp.repository.StudentDeviceTokenRepository;
import com.coachingerp.service.EntityLookupService;
import com.coachingerp.student.dto.DeviceTokenRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentDeviceTokenService {

    private final StudentDeviceTokenRepository tokenRepository;
    private final EntityLookupService lookupService;

    @Transactional
    public void saveToken(Long userId, DeviceTokenRequest request) {
        Student student = lookupService.studentByUserId(userId);
        StudentDeviceToken token = tokenRepository.findByStudentIdAndDeviceType(student.getId(), request.deviceType())
                .orElseGet(StudentDeviceToken::new);
        token.setStudent(student);
        token.setDeviceType(request.deviceType());
        token.setFcmToken(request.fcmToken());
        tokenRepository.save(token);
    }
}
