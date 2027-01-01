package org.enterprise.expensereimbursement.mapper;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.dto.response.AuditLogDetailResponseDto;
import org.enterprise.expensereimbursement.dto.request.AuditLogRequestDto;
import org.enterprise.expensereimbursement.dto.response.AuditLogSummaryResponseDto;
import org.enterprise.expensereimbursement.entity.AuditLog;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuditLogMapper {

    public AuditLog mapToEntity(AuditLogRequestDto requestDto){
        AuditLog auditLog = new AuditLog();
        auditLog.setTargetEntityId(requestDto.targetEntityId());
        auditLog.setTargetEntity(requestDto.targetEntity());
        return auditLog;
    }

    public AuditLogSummaryResponseDto mapToResponseSummary(@NotNull AuditLog log){
        return new AuditLogSummaryResponseDto(
                log.getId(),
                log.getActionName(),
                log.getPerformedBy(),
                log.getTargetEntity(),
                log.getTargetEntityId(),
                log.getExecutionTimeMs(),
                log.getCreatedAt()
        );
    }

    public AuditLogDetailResponseDto mapToResponseDetail(@NotNull AuditLog log){
        return new AuditLogDetailResponseDto(
                log.getId(),
                log.getActionName(),
                log.getPerformedBy(),
                log.getTargetEntity(),
                log.getTargetEntityId(),
                log.getExecutionTimeMs(),
                log.getCreatedAt()
        );
    }
}
