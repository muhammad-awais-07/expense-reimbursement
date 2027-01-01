package org.enterprise.expensereimbursement.dto.response;

import java.time.Instant;

public record AuditLogSummaryResponseDto(
        Long id,
        String actionName,
        String performedBy,
        String targetEntity,
        Long targetEntityId,
        Long executionMs,
        Instant createdAt) {

}
