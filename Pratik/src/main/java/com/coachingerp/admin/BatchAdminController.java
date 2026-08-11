package com.coachingerp.admin;

import com.coachingerp.admin.dto.BatchRequest;
import com.coachingerp.admin.dto.BatchResponse;
import com.coachingerp.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin/batches")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Batch Admin", description = "Create, update, list, and delete batches")
public class BatchAdminController {

    private final BatchAdminService batchAdminService;

    @PostMapping
    @Operation(
            summary = "Create a batch",
            description = "Creates a new batch and stores its fee, duration, and schedule in the same request."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Batch created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid batch payload"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<ApiResponse<BatchResponse>> create(@Valid @RequestBody BatchRequest request) {
        return ok("Batch created", batchAdminService.create(request));
    }

    @PutMapping("/{batchId}")
    @Operation(
            summary = "Update a batch",
            description = "Updates the full batch profile, including the configured fee."
    )
    public ResponseEntity<ApiResponse<BatchResponse>> update(@PathVariable Long batchId, @Valid @RequestBody BatchRequest request) {
        return ok("Batch updated", batchAdminService.update(batchId, request));
    }

    @DeleteMapping("/{batchId}")
    @Operation(summary = "Delete a batch")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long batchId) {
        batchAdminService.delete(batchId);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Batch deleted")
                .timestamp(LocalDateTime.now())
                .build());
    }

    @GetMapping
    @Operation(summary = "List batches")
    public ResponseEntity<ApiResponse<List<BatchResponse>>> list() {
        return ok("Batches fetched", batchAdminService.list());
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build());
    }
}
