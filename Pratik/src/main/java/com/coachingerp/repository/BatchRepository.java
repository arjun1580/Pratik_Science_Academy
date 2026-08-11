package com.coachingerp.repository;

import com.coachingerp.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BatchRepository extends JpaRepository<Batch, Long> {
    Optional<Batch> findByBatchCode(String batchCode);
    Optional<Batch> findByBatchName(String batchName);
}
