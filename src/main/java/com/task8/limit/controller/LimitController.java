package com.task8.limit.controller;

import com.task8.limit.dto.ConfirmOperationRequestDto;
import com.task8.limit.dto.LimitResponseDto;
import com.task8.limit.dto.ReserveLimitRequestDto;
import com.task8.limit.service.LimitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/limits")
@RequiredArgsConstructor
public class LimitController {

    private final LimitService limitService;

    /**
     * Получение текущего лимита пользователя.
     * Если пользователь не найден - автоматически создаётся с дефолтным лимитом.
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<LimitResponseDto> getUserLimit(@PathVariable Long userId) {
        log.info("GET /limits/user/{}", userId);
        LimitResponseDto response = limitService.getUserLimit(userId);
        return ResponseEntity.ok(response);
    }

    /**
     * Резервирование лимита перед операцией.
     */
    @PostMapping("/reserve")
    public ResponseEntity<LimitResponseDto> reserveLimit(@Valid @RequestBody ReserveLimitRequestDto request) {
        log.info("POST /limits/reserve - userId: {}, amount: {}", request.getUserId(), request.getAmount());
        LimitResponseDto response = limitService.reserveLimit(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Подтверждение или отмена операции.
     */
    @PostMapping("/confirm")
    public ResponseEntity<LimitResponseDto> confirmOperation(@Valid @RequestBody ConfirmOperationRequestDto request) {
        log.info("POST /limits/confirm - operationId: {}, success: {}", request.getOperationId(), request.isSuccess());
        LimitResponseDto response = limitService.confirmOperation(request);
        return ResponseEntity.ok(response);
    }
}