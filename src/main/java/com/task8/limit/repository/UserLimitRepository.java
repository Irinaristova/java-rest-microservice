package com.task8.limit.repository;

import com.task8.limit.entity.UserLimit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface UserLimitRepository extends JpaRepository<UserLimit, Long> {

    Optional<UserLimit> findByUserId(Long userId);

    @Modifying
    @Transactional
    @Query("UPDATE UserLimit u SET u.currentLimit = :newLimit, u.lastResetDate = :resetDate WHERE u.userId = :userId")
    int resetLimitByUserId(@Param("userId") Long userId, 
                           @Param("newLimit") BigDecimal newLimit, 
                           @Param("resetDate") LocalDate resetDate);

    @Modifying
    @Transactional
    @Query("UPDATE UserLimit u SET u.currentLimit = u.currentLimit - :amount WHERE u.userId = :userId AND u.currentLimit >= :amount")
    int decreaseLimit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Modifying
    @Transactional
    @Query("UPDATE UserLimit u SET u.currentLimit = u.currentLimit + :amount WHERE u.userId = :userId")
    int increaseLimit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Modifying
    @Transactional
    @Query("UPDATE UserLimit u SET u.reservedAmount = u.reservedAmount + :amount WHERE u.userId = :userId AND (u.currentLimit - u.reservedAmount) >= :amount")
    int reserveAmount(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    @Modifying
    @Transactional
    @Query("UPDATE UserLimit u SET u.reservedAmount = u.reservedAmount - :amount WHERE u.userId = :userId AND u.reservedAmount >= :amount")
    int releaseReservedAmount(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
}