package org.enterprise.expensereimbursement.dto.response;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.enterprise.expensereimbursement.constant.ClaimStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record SingleExpenseClaimResponseDto(

  @NotNull
  Long claimId,

  String title,
  String description,

  @NotNull
  Long employeeId,

  @NotNull
  String claimNumber,

  @NotNull
  BigDecimal totalAmount,

  @NotNull
  ClaimStatus claimStatus,
  OffsetDateTime submittedAt,

  List<@NotNull @Valid MultipleExpenseItemResponseDto> expenseItems,
  List<@NotNull @Valid ApprovalRecordResponseDto> approvalRecords
) {}
