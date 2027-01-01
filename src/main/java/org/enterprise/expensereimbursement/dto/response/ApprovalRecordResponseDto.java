package org.enterprise.expensereimbursement.dto.response;

import org.enterprise.expensereimbursement.constant.ApprovalAction;

import java.time.OffsetDateTime;

public record ApprovalRecordResponseDto(
        Long recordId,
        String managerName,
        ApprovalAction approvalAction,
        String comments,
        OffsetDateTime actionTimestamp
) {}
