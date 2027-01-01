package org.enterprise.expensereimbursement.dto.request;

public record ApprovalRecordRequestDto(
        Long claimId,
        Long managerId
) {}
