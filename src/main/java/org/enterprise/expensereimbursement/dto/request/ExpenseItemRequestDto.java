package org.enterprise.expensereimbursement.dto.request;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseItemRequestDto(
   String category,

   @NotNull
   BigDecimal amount,

   @NotNull
   String receiptUrl,
   String description,
   LocalDate expenseDate
) {}
