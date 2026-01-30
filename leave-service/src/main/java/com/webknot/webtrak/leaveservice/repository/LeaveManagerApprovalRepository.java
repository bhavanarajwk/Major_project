package com.webknot.webtrak.leaveservice.repository;

import com.webknot.webtrak.leaveservice.entity.LeaveManagerApproval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LeaveManagerApprovalRepository extends JpaRepository<LeaveManagerApproval, UUID> {

    List<LeaveManagerApproval> findByLeaveRequestId(UUID leaveRequestId);

    Optional<LeaveManagerApproval> findByLeaveRequestIdAndProjectId(UUID leaveRequestId, UUID projectId);
}
