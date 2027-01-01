package org.enterprise.expensereimbursement.dto.request;

public record AuditLogRequestDto(
        String targetEntity,
        Long targetEntityId
) {}
