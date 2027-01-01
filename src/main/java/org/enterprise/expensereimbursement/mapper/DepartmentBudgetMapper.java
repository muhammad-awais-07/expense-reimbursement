package org.enterprise.expensereimbursement.mapper;

import org.enterprise.expensereimbursement.dto.request.DepartmentBudgetsRequestDto;
import org.enterprise.expensereimbursement.dto.response.DepartmentBudgetsResponseDto;
import org.enterprise.expensereimbursement.entity.Department;
import org.enterprise.expensereimbursement.entity.DepartmentBudget;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DepartmentBudgetMapper {

    public DepartmentBudget mapToEntity(DepartmentBudgetsRequestDto requestDto, Department department){
        DepartmentBudget departmentBudget = new DepartmentBudget();
        departmentBudget.setDepartment(department);
        departmentBudget.setFiscalYear(requestDto.year());
        departmentBudget.setAllocatedAmount(requestDto.amount());
        departmentBudget.setSpentAmount(BigDecimal.ZERO); // spent amount will be zero for a new budget
        return departmentBudget;
    }

    public DepartmentBudgetsResponseDto mapToResponseDto(DepartmentBudget budget){
        return new DepartmentBudgetsResponseDto(
                budget.getId(),
                budget.getFiscalYear(),
                budget.getAllocatedAmount(),
                budget.getSpentAmount()
        );
    }
}
