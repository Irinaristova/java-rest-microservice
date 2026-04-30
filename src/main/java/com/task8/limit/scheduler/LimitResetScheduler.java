package com.task8.limit.scheduler;

import com.task8.limit.service.LimitService;
import com.task8.limit.service.ScheduledLimitResetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class LimitResetScheduler {

    private final ScheduledLimitResetService limitResetService;
    private final LimitService limitService;

    @Value("${limit.reservation-timeout-minutes:30}")
    private int reservationTimeoutMinutes;

    /**
     * Каждый день в 00:00 сбрасывает лимиты всех пользователей до стандартного значения.
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void resetDailyLimits() {
        log.info("Starting daily limit reset...");
        try {
            int count = limitResetService.resetAllLimits();
            log.info("Daily limit reset completed. Reset count: {}", count);
        } catch (Exception e) {
            log.error("Failed to reset daily limits", e);
        }
    }

    /**
     * Каждые 5 минут восстанавливаем просроченные резервирования.
     */
    @Scheduled(fixedDelay = 300000, initialDelay = 60000)
    public void restoreExpiredReservations() {
        log.info("Checking for expired reservations...");
        try {
            int restoredCount = limitService.restoreExpiredReservations(reservationTimeoutMinutes);
            if (restoredCount > 0) {
                log.info("Restored {} expired reservations", restoredCount);
            }
        } catch (Exception e) {
            log.error("Failed to restore expired reservations", e);
        }
    }
}