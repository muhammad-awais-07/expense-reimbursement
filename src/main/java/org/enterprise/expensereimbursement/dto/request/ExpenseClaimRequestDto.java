package org.enterprise.expensereimbursement.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record ExpenseClaimRequestDto(
        String title,
        String description,

        @NotNull
        Long employeeId,

        @NotNull
        Long departmentId,

        List<@NotNull @Valid ExpenseItemRequestDto> expenseItems
) {}
