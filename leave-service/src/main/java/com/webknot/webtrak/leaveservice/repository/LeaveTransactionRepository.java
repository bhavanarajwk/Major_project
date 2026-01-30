package com.webknot.webtrak.leaveservice.repository;

import com.webknot.webtrak.leaveservice.entity.LeaveTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LeaveTransactionRepository extends JpaRepository<LeaveTransaction, UUID> {

    List<LeaveTransaction> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
}
