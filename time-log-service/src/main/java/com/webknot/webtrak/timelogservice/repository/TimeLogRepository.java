package com.webknot.webtrak.timelogservice.repository;

import com.webknot.webtrak.timelogservice.entity.TimeLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TimeLogRepository extends JpaRepository<TimeLog, UUID> {

    Optional<TimeLog> findByIdAndDeletedFalse(UUID id);

    Page<TimeLog> findByUserIdAndDeletedFalseOrderByLogDateDesc(UUID userId, Pageable pageable);

    @Query("SELECT t FROM TimeLog t WHERE t.deleted = false " +
            "AND (:userId IS NULL OR t.userId = :userId) " +
            "AND (:projectId IS NULL OR t.projectId = :projectId) " +
            "AND (:fromDate IS NULL OR t.logDate >= :fromDate) " +
            "AND (:toDate IS NULL OR t.logDate <= :toDate)")
    Page<TimeLog> findAllFiltered(@Param("userId") UUID userId,
                                 @Param("projectId") UUID projectId,
                                 @Param("fromDate") LocalDate fromDate,
                                 @Param("toDate") LocalDate toDate,
                                 Pageable pageable);

    List<TimeLog> findByUserIdAndLogDateAndDeletedFalse(UUID userId, LocalDate logDate);

    @Query("SELECT COALESCE(SUM(t.hours), 0) FROM TimeLog t WHERE t.deleted = false AND t.userId = :userId AND t.logDate = :logDate")
    Double sumHoursByUserIdAndLogDate(@Param("userId") UUID userId, @Param("logDate") LocalDate logDate);
}
