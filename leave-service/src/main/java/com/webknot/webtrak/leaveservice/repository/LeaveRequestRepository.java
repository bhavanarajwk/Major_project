package com.webknot.webtrak.leaveservice.repository;

import com.webknot.webtrak.leaveservice.entity.LeaveRequest;
import com.webknot.webtrak.leaveservice.entity.LeaveStatus;
import com.webknot.webtrak.leaveservice.entity.LeaveType;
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
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, UUID> {

    Optional<LeaveRequest> findByIdAndDeletedFalse(UUID id);

    List<LeaveRequest> findByUserIdAndDeletedFalseOrderByFromDateDesc(UUID userId, Pageable pageable);

    @Query("SELECT l FROM LeaveRequest l WHERE l.deleted = false " +
            "AND l.userId = :userId " +
            "AND l.status IN :statuses " +
            "AND ((l.fromDate <= :to AND l.toDate >= :from))")
    List<LeaveRequest> findOverlapping(@Param("userId") UUID userId,
                                      @Param("from") LocalDate from,
                                      @Param("to") LocalDate to,
                                      @Param("statuses") List<LeaveStatus> statuses);

    @Query("SELECT l FROM LeaveRequest l WHERE l.deleted = false " +
            "AND (:userId IS NULL OR l.userId = :userId) " +
            "AND (:leaveType IS NULL OR l.leaveType = :leaveType) " +
            "AND (:year IS NULL OR FUNCTION('YEAR', l.fromDate) = :year) " +
            "AND (:month IS NULL OR FUNCTION('MONTH', l.fromDate) = :month)")
    Page<LeaveRequest> findAllFiltered(@Param("userId") UUID userId,
                                      @Param("leaveType") LeaveType leaveType,
                                      @Param("year") Integer year,
                                      @Param("month") Integer month,
                                      Pageable pageable);

    @Query("SELECT l FROM LeaveRequest l WHERE l.deleted = false AND l.status = :status AND l.fromDate = :fromDate")
    List<LeaveRequest> findByStatusAndFromDate(@Param("status") LeaveStatus status, @Param("fromDate") LocalDate fromDate);
}
