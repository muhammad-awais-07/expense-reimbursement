package org.enterprise.expensereimbursement.dto.response;

import jakarta.validation.constraints.NotNull;
import org.enterprise.expensereimbursement.constant.ClaimStatus;
import java.math.BigDecimal;

public record MultipleExpenseClaimResponseDto(

   @NotNull
   Long claimId,

   @NotNull
   String claimNumber,

   @NotNull
   BigDecimal totalAmount,

   @NotNull
   ClaimStatus claimStatus
) {}
