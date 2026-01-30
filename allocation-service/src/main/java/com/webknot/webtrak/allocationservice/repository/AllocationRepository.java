package com.webknot.webtrak.allocationservice.repository;

import com.webknot.webtrak.allocationservice.entity.Allocation;
import com.webknot.webtrak.allocationservice.entity.AllocationType;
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
public interface AllocationRepository extends JpaRepository<Allocation, UUID> {

    List<Allocation> findByUserIdAndActiveTrueAndDeletedFalse(UUID userId);

    List<Allocation> findByProjectIdAndActiveTrueAndDeletedFalse(UUID projectId);

    @Query("SELECT a FROM Allocation a WHERE a.deleted = false AND a.active = true " +
            "AND (:projectCode IS NULL OR a.projectCode = :projectCode) " +
            "AND (:userId IS NULL OR a.userId = :userId) " +
            "AND (:allocationType IS NULL OR a.allocationType = :allocationType) " +
            "AND (:search IS NULL OR :search = '' OR LOWER(a.projectCode) LIKE LOWER(CONCAT('%', :search, '%')) )")
    Page<Allocation> findAllFiltered(@Param("projectCode") String projectCode,
                                    @Param("userId") UUID userId,
                                    @Param("allocationType") AllocationType allocationType,
                                    @Param("search") String search,
                                    Pageable pageable);

    @Query("SELECT a FROM Allocation a WHERE a.deleted = false AND a.active = true AND a.endDate BETWEEN :from AND :to")
    List<Allocation> findExpiring(@Param("from") LocalDate from, @Param("to") LocalDate to);

    Optional<Allocation> findByIdAndDeletedFalse(UUID id);
}
