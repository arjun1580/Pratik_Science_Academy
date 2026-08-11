package com.coachingerp.entity;

import com.coachingerp.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "students")
public class Student extends BaseEntity {

    @Column(nullable = false, unique = true, length = 50,name = "student_code")
    private String studentCode;

    @Column(name = "attendance_id", nullable = false, unique = true, length = 50)
    private String attendanceId;

    @Column(nullable = false, length = 80,name = "first_name")
    private String firstName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Gender gender;
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "phone_number1", nullable = false, length = 20)
    private String phone;

    @Column(name = "phone_number2", length = 20)
    private String phoneNumber2;

    @Column(length = 400)
    private String address;

    @Column(name = "date_of_admission", nullable = false)
    private LocalDate admissionDate;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal fees;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", nullable = false)
    private Batch batch;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private users user;
}
