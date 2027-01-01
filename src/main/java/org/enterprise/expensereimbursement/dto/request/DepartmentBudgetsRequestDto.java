package org.enterprise.expensereimbursement.dto.request;

import java.math.BigDecimal;

public record DepartmentBudgetsRequestDto(
   Long departmentId,
   Integer year,
   BigDecimal amount
) {}
