package org.enterprise.expensereimbursement.service;

import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.dto.context.AuditLogContext;
import org.enterprise.expensereimbursement.dto.request.AuditLogRequestDto;
import org.enterprise.expensereimbursement.dto.response.AuditLogSummaryResponseDto;
import org.enterprise.expensereimbursement.entity.AuditLog;
import org.enterprise.expensereimbursement.mapper.AuditLogMapper;
import org.enterprise.expensereimbursement.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogMapper auditLogMapper;
    private final AuditLogRepository auditLogRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)

    public AuditLogSummaryResponseDto createAudit(AuditLogRequestDto request, AuditLogContext context){
        AuditLog audit = auditLogMapper.mapToEntity(request);
        audit.setExecutionTimeMs(context.getExecutionTimeMs());
        audit.setActionName(context.getActionName());
        audit.setPerformedBy(context.getPerformedBy());
        auditLogRepository.save(audit);
        return auditLogMapper.mapToResponseSummary(audit);
    }
}
