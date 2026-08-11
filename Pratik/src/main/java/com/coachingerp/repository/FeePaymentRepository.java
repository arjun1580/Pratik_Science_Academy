package com.coachingerp.repository;

import com.coachingerp.entity.FeePayment;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FeePaymentRepository extends JpaRepository<FeePayment, Long> {
    List<FeePayment> findByStudentFeeIdOrderByPaymentDateDesc(Long studentFeeId);

    @Query("select coalesce(sum(fp.amount), 0) from FeePayment fp")
    BigDecimal sumAllPayments();

    @Query("select coalesce(sum(fp.amount), 0) from FeePayment fp where fp.studentFee.student.id = :studentId")
    BigDecimal sumPaymentsByStudentId(@Param("studentId") Long studentId);

    void deleteByStudentFeeIdIn(List<Long> studentFeeIds);
}
