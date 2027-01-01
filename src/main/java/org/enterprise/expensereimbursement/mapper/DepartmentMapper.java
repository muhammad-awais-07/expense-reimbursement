package org.enterprise.expensereimbursement.mapper;

import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.dto.request.DepartmentRequestDto;
import org.enterprise.expensereimbursement.dto.response.DepartmentBudgetsResponseDto;
import org.enterprise.expensereimbursement.dto.response.MultipleDepartmentResponseDto;
import org.enterprise.expensereimbursement.dto.response.MultipleEmployeeResponseDto;
import org.enterprise.expensereimbursement.dto.response.SingleDepartmentResponseDto;
import org.enterprise.expensereimbursement.entity.Department;
import org.enterprise.expensereimbursement.entity.DepartmentBudget;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DepartmentMapper {

    private final DepartmentBudgetMapper departmentBudgetMapper;
    private final EmployeeMapper employeeMapper;

    public Department mapToEntity(DepartmentRequestDto requestDto){
        Department department = new Department();
        department.setName(requestDto.departmentName());
        department.setCode(requestDto.departmentCode());
        return department;
    }

    public SingleDepartmentResponseDto mapToSingleResponseDto(Department department, List<DepartmentBudget> budgets){
        List<MultipleEmployeeResponseDto> employeeResponseDtoList = MapperUtil
                .mapList(department.getEmployees(), employeeMapper::mapToMultipleResponseDto);
        List<DepartmentBudgetsResponseDto> budgetsResponseDtoList = MapperUtil
                .mapList(budgets, departmentBudgetMapper::mapToResponseDto);

        return new SingleDepartmentResponseDto(
                department.getId(),
                department.getName(),
                department.getCode(),
                employeeResponseDtoList,
                budgetsResponseDtoList
        );
    }

    public SingleDepartmentResponseDto mapToSingleResponseDto(Department department){
        List<MultipleEmployeeResponseDto> employeeResponseDtoList = MapperUtil
                .mapList(department.getEmployees(), employeeMapper::mapToMultipleResponseDto);
        List<DepartmentBudgetsResponseDto> budgetsResponseDtoList = MapperUtil
                .mapList(department.getBudgets(), departmentBudgetMapper::mapToResponseDto);

        return new SingleDepartmentResponseDto(
                department.getId(),
                department.getName(),
                department.getCode(),
                employeeResponseDtoList,
                budgetsResponseDtoList
        );
    }

    public MultipleDepartmentResponseDto mapToMultipleResponseDto(Department department){
        return new MultipleDepartmentResponseDto(
                department.getId(),
                department.getName(),
                department.getCode()
        );
    }
}
