package com.task8.limit.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConfirmOperationRequestDto {

    @NotBlank(message = "Operation ID is required")
    private String operationId;

    private boolean success;
}