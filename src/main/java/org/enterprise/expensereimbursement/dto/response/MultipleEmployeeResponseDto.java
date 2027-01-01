package org.enterprise.expensereimbursement.dto.response;

import org.enterprise.expensereimbursement.constant.EmployeeRole;

public record MultipleEmployeeResponseDto(
        Long employeeId,
        String employeeName,
        EmployeeRole employeeRole,
        String email
) {}
