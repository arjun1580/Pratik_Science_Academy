package com.coachingerp.entity;

import com.coachingerp.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "batches")
public class Batch extends BaseEntity {

    @Column(nullable = false, unique = true, length = 50,name = "batch_code")
    private String batchCode;

    @Column(nullable = false, unique = true, length = 80,name = "batch_name")
    private String batchName;

    @Column(length = 500)
    private String description;

    @Column(nullable = false,name = "duration_months")
    private Integer durationMonths;

    @Column(nullable = false, precision = 12, scale = 2,name = "total_fee")
    private BigDecimal totalFee;

    @Column(nullable = false,name = "start_date")
    private LocalDate startDate;
    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;
}
