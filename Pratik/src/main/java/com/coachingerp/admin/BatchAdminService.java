package com.coachingerp.admin;

import com.coachingerp.admin.dto.BatchRequest;
import com.coachingerp.admin.dto.BatchResponse;
import com.coachingerp.entity.Batch;
import com.coachingerp.exception.BusinessException;
import com.coachingerp.repository.BatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BatchAdminService {

    private final BatchRepository batchRepository;

    @Transactional
    public BatchResponse create(BatchRequest request) {
        batchRepository.findByBatchCode(request.batchCode()).ifPresent(existing -> {
            throw new BusinessException("Batch code already exists");
        });
        batchRepository.findByBatchName(request.batchName()).ifPresent(existing -> {
            throw new BusinessException("Batch name already exists");
        });
        Batch batch = new Batch();
        apply(batch, request);
        return toResponse(batchRepository.save(batch));
    }

    @Transactional
    public BatchResponse update(Long batchId, BatchRequest request) {
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new BusinessException("Batch not found"));
        batchRepository.findByBatchCode(request.batchCode())
                .filter(existing -> !existing.getId().equals(batchId))
                .ifPresent(existing -> {
                    throw new BusinessException("Batch code already exists");
                });
        batchRepository.findByBatchName(request.batchName())
                .filter(existing -> !existing.getId().equals(batchId))
                .ifPresent(existing -> {
                    throw new BusinessException("Batch name already exists");
                });
        apply(batch, request);
        return toResponse(batch);
    }

    @Transactional
    public void delete(Long batchId) {
        batchRepository.delete(batchRepository.findById(batchId)
                .orElseThrow(() -> new BusinessException("Batch not found")));
    }

    @Transactional(readOnly = true)
    public List<BatchResponse> list() {
        return batchRepository.findAll().stream().map(this::toResponse).toList();
    }

    private void apply(Batch batch, BatchRequest request) {
        batch.setBatchCode(request.batchCode());
        batch.setBatchName(request.batchName());
        batch.setDescription(request.description());
        batch.setDurationMonths(request.durationMonths());
        batch.setTotalFee(request.totalFee());
        batch.setStartDate(request.startDate());
        batch.setEndDate(request.endDate());
        batch.setActive(request.active());
    }

    private BatchResponse toResponse(Batch batch) {
        return new BatchResponse(
                batch.getId(),
                batch.getBatchCode(),
                batch.getBatchName(),
                batch.getDescription(),
                batch.getDurationMonths(),
                batch.getTotalFee(),
                batch.getStartDate(),
                batch.getEndDate(),
                batch.isActive()
        );
    }
}
