package com.coachingerp.entity;

import com.coachingerp.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "teachers")
public class Teacher extends BaseEntity {

    @Column(nullable = false, unique = true, length = 50,name = "employee_code")
    private String employeeCode;

    @Column(nullable = false, length = 80,name = "first_name")
    private String firstName;

    @Column(nullable = false, length = 80,name = "last_name")
    private String lastName;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(length = 120)
    private String qualification;

    @Column(length = 120)
    private String specialization;

    @Column(nullable = false,name = "joining_date")
    private LocalDate joiningDate;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private users user;
}
