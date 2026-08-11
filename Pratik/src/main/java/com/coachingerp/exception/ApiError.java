package com.coachingerp.exception;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

@Builder
public record ApiError(
        String message,
        int status,
        String path,
        LocalDateTime timestamp,
        List<String> details
) {
}
