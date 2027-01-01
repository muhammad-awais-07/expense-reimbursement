package org.enterprise.expensereimbursement.dto.response;

public record MultipleDepartmentResponseDto(
   Long departmentId,
   String departmentName,
   String departmentCode
) {}
