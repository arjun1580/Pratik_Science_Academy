package com.coachingerp.entity;

import com.coachingerp.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "student_push_token",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_student_push_token_student", columnNames = {"student_id"}),
                @UniqueConstraint(name = "uk_student_push_token_fcm", columnNames = {"fcm_token"})
        }
)
public class StudentPushToken extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "fcm_token", nullable = false, length = 255)
    private String fcmToken;
}
