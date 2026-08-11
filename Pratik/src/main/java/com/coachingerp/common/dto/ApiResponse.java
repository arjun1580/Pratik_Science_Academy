package com.coachingerp.common.dto;

import java.time.LocalDateTime;
import lombok.Builder;

@Builder
public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        LocalDateTime timestamp
) {
}
