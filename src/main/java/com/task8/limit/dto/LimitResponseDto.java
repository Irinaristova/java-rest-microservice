package com.task8.limit.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class LimitResponseDto {
    private Long userId;
    private BigDecimal currentLimit;
    private BigDecimal reservedAmount;
    private BigDecimal availableLimit;
    private LocalDate lastResetDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}