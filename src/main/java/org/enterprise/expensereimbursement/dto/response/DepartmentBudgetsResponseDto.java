package org.enterprise.expensereimbursement.dto.response;

import java.math.BigDecimal;

public record DepartmentBudgetsResponseDto(
   Long budgetId,
   Integer year,
   BigDecimal departmentAmount,
   BigDecimal spentAmount
) {}
