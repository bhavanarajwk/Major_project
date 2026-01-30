package com.webknot.webtrak.requestservice.repository;

import com.webknot.webtrak.requestservice.entity.RequestManagerApproval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RequestManagerApprovalRepository extends JpaRepository<RequestManagerApproval, UUID> {

    Optional<RequestManagerApproval> findByRequestIdAndProjectId(UUID requestId, UUID projectId);
}
