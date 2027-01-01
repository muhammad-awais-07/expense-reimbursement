package org.enterprise.expensereimbursement.dto.response;

import org.enterprise.expensereimbursement.constant.EmployeeRole;

import java.util.List;

public record SingleEmployeeResponseDto(
    Long employeeId,
    String fullName,
    Long departmentId,
    EmployeeRole employeeRole,
    Long managerId,
    List<MultipleExpenseClaimResponseDto> expenseClaims,
    List<MultipleEmployeeResponseDto> reportingEmployees
){}
