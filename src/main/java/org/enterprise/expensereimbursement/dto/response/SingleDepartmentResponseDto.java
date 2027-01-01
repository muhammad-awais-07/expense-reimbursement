package org.enterprise.expensereimbursement.dto.response;

import java.util.List;

public record SingleDepartmentResponseDto(
        Long departmentId,
        String departmentName,
        String departmentCode,
        List<MultipleEmployeeResponseDto> employees,
        List<DepartmentBudgetsResponseDto> budgets
) {}
