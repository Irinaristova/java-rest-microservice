package com.task8.limit.service;

import com.task8.limit.dto.ConfirmOperationRequestDto;
import com.task8.limit.dto.LimitResponseDto;
import com.task8.limit.dto.ReserveLimitRequestDto;
import com.task8.limit.entity.LimitOperation;
import com.task8.limit.entity.UserLimit;
import com.task8.limit.enums.OperationStatus;
import com.task8.limit.exception.LimitException;
import com.task8.limit.repository.LimitOperationRepository;
import com.task8.limit.repository.UserLimitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LimitService {

    private final UserLimitRepository userLimitRepository;
    private final LimitOperationRepository limitOperationRepository;

    @Value("${limit.default:100000.00}")
    private BigDecimal defaultLimit;

    /**
     * Получение текущего лимита пользователя.
     * Если пользователь не найден - создаётся новая запись с дефолтным лимитом.
     */
    public LimitResponseDto getUserLimit(Long userId) {
        UserLimit userLimit = getOrCreateUserLimit(userId);
        return toResponseDto(userLimit);
    }

    /**
     * Резервирование лимита перед операцией.
     */
    @Transactional
    public LimitResponseDto reserveLimit(ReserveLimitRequestDto request) {
        Long userId = request.getUserId();
        String operationId = request.getOperationId();
        BigDecimal amount = request.getAmount();

        log.info("Reserving limit: userId={}, operationId={}, amount={}", userId, operationId, amount);

        // Проверка на дублирование операции
        Optional<LimitOperation> existingOp = limitOperationRepository.findByOperationId(operationId);
        if (existingOp.isPresent()) {
            throw new LimitException("Operation already exists: " + operationId);
        }

        // Получаем или создаём запись о лимите пользователя
        UserLimit userLimit = getOrCreateUserLimit(userId);
        userLimitRepository.flush();

        // Проверяем доступность лимита
        BigDecimal availableLimit = userLimit.getAvailableLimit();
        if (availableLimit.compareTo(amount) < 0) {
            throw new LimitException(String.format(
                    "Insufficient limit. Required: %.2f, Available: %.2f", amount, availableLimit));
        }

        // Резервируем сумму
        int updated = userLimitRepository.reserveAmount(userId, amount);
        if (updated == 0) {
            throw new LimitException("Failed to reserve limit. Please try again.");
        }

        // Создаём запись об операции
        LimitOperation operation = new LimitOperation();
        operation.setOperationId(operationId);
        operation.setUserId(userId);
        operation.setAmount(amount);
        operation.setStatus(OperationStatus.RESERVED);
        operation.setReservedAt(LocalDateTime.now());
        limitOperationRepository.save(operation);

        log.info("Limit reserved successfully: userId={}, operationId={}", userId, operationId);

        return getUserLimit(userId);
    }

    /**
     * Подтверждение операции и списание лимита.
     */
    @Transactional
    public LimitResponseDto confirmOperation(ConfirmOperationRequestDto request) {
        String operationId = request.getOperationId();
        boolean success = request.isSuccess();

        log.info("Confirming operation: operationId={}, success={}", operationId, success);

        LimitOperation operation = limitOperationRepository.findByOperationId(operationId)
                .orElseThrow(() -> new LimitException("Operation not found: " + operationId));

        if (operation.getStatus() != OperationStatus.RESERVED) {
            throw new LimitException("Operation is not in RESERVED state: " + operation.getStatus());
        }

        if (success) {
            // Подтверждение: списываем зарезервированную сумму
            operation.setStatus(OperationStatus.CONFIRMED);
            operation.setConfirmedAt(LocalDateTime.now());

            int updated = userLimitRepository.decreaseLimit(operation.getUserId(), operation.getAmount());
            if (updated == 0) {
                throw new LimitException("Failed to decrease limit. User or limit not found.");
            }

            // Освобождаем резерв
            userLimitRepository.releaseReservedAmount(operation.getUserId(), operation.getAmount());

            log.info("Operation confirmed and limit decreased: operationId={}", operationId);

        } else {
            // Операция не успешна: возвращаем резерв
            operation.setStatus(OperationStatus.CANCELLED);
            operation.setCancelledAt(LocalDateTime.now());

            int released = userLimitRepository.releaseReservedAmount(operation.getUserId(), operation.getAmount());
            if (released == 0) {
                log.warn("Failed to release reserved amount for cancelled operation: {}", operationId);
            }

            log.info("Operation cancelled and limit restored: operationId={}", operationId);
        }

        limitOperationRepository.save(operation);

        return getUserLimit(operation.getUserId());
    }

    /**
     * Восстановление лимита после неуспешной операции.
     * Стратегия: ищем операции со статусом RESERVED старше N минут и восстанавливаем.
     */
    @Transactional
    public int restoreExpiredReservations(int timeoutMinutes) {
        LocalDateTime timeout = LocalDateTime.now().minusMinutes(timeoutMinutes);
        List<LimitOperation> expiredOperations = limitOperationRepository
                .findByStatusAndReservedAtBefore(OperationStatus.RESERVED, timeout);

        int restoredCount = 0;

        for (LimitOperation operation : expiredOperations) {
            try {
                log.info("Restoring expired reservation: operationId={}, userId={}, amount={}",
                        operation.getOperationId(), operation.getUserId(), operation.getAmount());

                int released = userLimitRepository.releaseReservedAmount(operation.getUserId(), operation.getAmount());

                if (released > 0) {
                    operation.setStatus(OperationStatus.RESTORED);
                    operation.setRestoredAt(LocalDateTime.now());
                    limitOperationRepository.save(operation);
                    restoredCount++;
                    log.info("Restored expired reservation: operationId={}", operation.getOperationId());
                }
            } catch (Exception e) {
                log.error("Failed to restore reservation: operationId={}", operation.getOperationId(), e);
            }
        }

        return restoredCount;
    }

    /**
     * Получение или создание записи о лимите пользователя.
     */
    private UserLimit getOrCreateUserLimit(Long userId) {
        return userLimitRepository.findByUserId(userId)
                .orElseGet(() -> createNewUserLimit(userId));
    }

    /**
     * Создание новой записи о лимите пользователя с дефолтным значением.
     */
    @Transactional
    public UserLimit createNewUserLimit(Long userId) {
        log.info("Creating new limit for user: {}", userId);

        UserLimit userLimit = new UserLimit();
        userLimit.setUserId(userId);
        userLimit.setCurrentLimit(defaultLimit);
        userLimit.setReservedAmount(BigDecimal.ZERO);
        userLimit.setLastResetDate(LocalDate.now());

        return userLimitRepository.save(userLimit);
    }

    private LimitResponseDto toResponseDto(UserLimit userLimit) {
        return LimitResponseDto.builder()
                .userId(userLimit.getUserId())
                .currentLimit(userLimit.getCurrentLimit())
                .reservedAmount(userLimit.getReservedAmount())
                .availableLimit(userLimit.getAvailableLimit())
                .lastResetDate(userLimit.getLastResetDate())
                .createdAt(userLimit.getCreatedAt())
                .updatedAt(userLimit.getUpdatedAt())
                .build();
    }
}