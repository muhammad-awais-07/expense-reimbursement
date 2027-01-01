package org.enterprise.expensereimbursement.repository;

import org.enterprise.expensereimbursement.entity.ApprovalRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApprovalRecordRepository extends JpaRepository<ApprovalRecord, Long> {
    
    List<ApprovalRecord> getAllByClaimId(Long claimId);
}
