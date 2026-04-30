package com.task8.limit.service;

import com.task8.limit.repository.UserLimitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduledLimitResetService {

    private final UserLimitRepository userLimitRepository;

    @Value("${limit.default:100000.00}")
    private BigDecimal defaultLimit;

    @Transactional
    public int resetAllLimits() {
        log.info("Resetting limits for all users to default value: {}", defaultLimit);

        LocalDate today = LocalDate.now();
        int updatedCount = 0;

        // Обновляем лимиты всех пользователей
        var allLimits = userLimitRepository.findAll();
        for (var userLimit : allLimits) {
            userLimit.setCurrentLimit(defaultLimit);
            userLimit.setReservedAmount(BigDecimal.ZERO);
            userLimit.setLastResetDate(today);
            updatedCount++;
        }

        userLimitRepository.saveAll(allLimits);

        log.info("Reset limits for {} users", updatedCount);
        return updatedCount;
    }
}