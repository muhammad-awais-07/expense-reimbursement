package org.enterprise.expensereimbursement.repository;

import org.enterprise.expensereimbursement.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
