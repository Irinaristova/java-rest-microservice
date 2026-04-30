package com.task8.limit.repository;

import com.task8.limit.entity.LimitOperation;
import com.task8.limit.enums.OperationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LimitOperationRepository extends JpaRepository<LimitOperation, Long> {

    Optional<LimitOperation> findByOperationId(String operationId);

    List<LimitOperation> findByUserIdAndStatus(Long userId, OperationStatus status);

    List<LimitOperation> findByStatusAndReservedAtBefore(OperationStatus status, LocalDateTime dateTime);

    @Modifying
    @Transactional
    @Query("UPDATE LimitOperation l SET l.status = :status, l.confirmedAt = :confirmedAt WHERE l.operationId = :operationId")
    int confirmOperation(@Param("operationId") String operationId, 
                         @Param("status") OperationStatus status, 
                         @Param("confirmedAt") LocalDateTime confirmedAt);

    @Modifying
    @Transactional
    @Query("UPDATE LimitOperation l SET l.status = :status, l.cancelledAt = :cancelledAt WHERE l.operationId = :operationId")
    int cancelOperation(@Param("operationId") String operationId, 
                        @Param("status") OperationStatus status, 
                        @Param("cancelledAt") LocalDateTime cancelledAt);

    @Modifying
    @Transactional
    @Query("UPDATE LimitOperation l SET l.status = :status, l.restoredAt = :restoredAt WHERE l.operationId = :operationId")
    int restoreOperation(@Param("operationId") String operationId, 
                         @Param("status") OperationStatus status, 
                         @Param("restoredAt") LocalDateTime restoredAt);
}