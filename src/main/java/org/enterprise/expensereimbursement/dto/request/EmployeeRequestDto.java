package org.enterprise.expensereimbursement.dto.request;

import jakarta.validation.constraints.NotNull;

public record EmployeeRequestDto (

        @NotNull
        String firstName,

        @NotNull
        String lastName,

        @NotNull
        String email,
        String employeeRole,

        @NotNull
        Long departmentId,

        @NotNull
        Long managerId
) {}
