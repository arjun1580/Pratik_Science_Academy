package com.coachingerp.repository;

import com.coachingerp.entity.StudentPushToken;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentPushTokenRepository extends JpaRepository<StudentPushToken, Long> {
    Optional<StudentPushToken> findByStudentId(Long studentId);
    List<StudentPushToken> findByStudentIdIn(Collection<Long> studentIds);
    Optional<StudentPushToken> findByFcmToken(String fcmToken);
    void deleteByStudentIdIn(Collection<Long> studentIds);
    void deleteByFcmTokenIn(Collection<String> fcmTokens);
}
