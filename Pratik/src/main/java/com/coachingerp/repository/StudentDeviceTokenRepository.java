package com.coachingerp.repository;

import com.coachingerp.entity.StudentDeviceToken;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentDeviceTokenRepository extends JpaRepository<StudentDeviceToken, Long> {
    Optional<StudentDeviceToken> findByStudentIdAndDeviceType(Long studentId, com.coachingerp.entity.DeviceType deviceType);
    List<StudentDeviceToken> findByStudentId(Long studentId);
    void deleteByStudentIdIn(List<Long> studentIds);
}
