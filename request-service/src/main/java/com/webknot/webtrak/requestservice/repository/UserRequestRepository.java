package com.webknot.webtrak.requestservice.repository;

import com.webknot.webtrak.requestservice.entity.RequestStatus;
import com.webknot.webtrak.requestservice.entity.RequestType;
import com.webknot.webtrak.requestservice.entity.UserRequest;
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
public interface UserRequestRepository extends JpaRepository<UserRequest, UUID> {

    Optional<UserRequest> findByIdAndDeletedFalse(UUID id);

    Page<UserRequest> findByUserIdAndDeletedFalseOrderByFromDateDesc(UUID userId, Pageable pageable);

    @Query("SELECT r FROM UserRequest r WHERE r.deleted = false " +
            "AND r.userId = :userId " +
            "AND r.status IN :statuses " +
            "AND ((r.fromDate <= :to AND r.toDate >= :from))")
    List<UserRequest> findOverlapping(@Param("userId") UUID userId,
                                     @Param("from") LocalDate from,
                                     @Param("to") LocalDate to,
                                     @Param("statuses") List<RequestStatus> statuses);

    @Query("SELECT r FROM UserRequest r WHERE r.deleted = false " +
            "AND (:userId IS NULL OR r.userId = :userId) " +
            "AND (:requestType IS NULL OR r.requestType = :requestType) " +
            "AND (:fromDate IS NULL OR r.fromDate >= :fromDate) " +
            "AND (:toDate IS NULL OR r.toDate <= :toDate)")
    Page<UserRequest> findAllFiltered(@Param("userId") UUID userId,
                                     @Param("requestType") RequestType requestType,
                                     @Param("fromDate") LocalDate fromDate,
                                     @Param("toDate") LocalDate toDate,
                                     Pageable pageable);
}
