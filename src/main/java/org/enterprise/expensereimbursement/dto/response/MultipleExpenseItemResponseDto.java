package org.enterprise.expensereimbursement.dto.response;

import java.math.BigDecimal;

public record MultipleExpenseItemResponseDto(
        Long itemId,
        BigDecimal amount,
        String receiptUrl
) {}
