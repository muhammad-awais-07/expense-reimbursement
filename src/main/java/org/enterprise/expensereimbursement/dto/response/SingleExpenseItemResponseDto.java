package org.enterprise.expensereimbursement.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SingleExpenseItemResponseDto(
        Long itemId,
        String category,
        BigDecimal amount,
        String receiptUrl,
        LocalDate expenseDate
) {}
