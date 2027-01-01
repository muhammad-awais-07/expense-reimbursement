package org.enterprise.expensereimbursement.mapper;

import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.constant.EmployeeRole;
import org.enterprise.expensereimbursement.dto.request.EmployeeRequestDto;
import org.enterprise.expensereimbursement.dto.response.MultipleEmployeeResponseDto;
import org.enterprise.expensereimbursement.dto.response.MultipleExpenseClaimResponseDto;
import org.enterprise.expensereimbursement.dto.response.SingleEmployeeResponseDto;
import org.enterprise.expensereimbursement.entity.Department;
import org.enterprise.expensereimbursement.entity.Employee;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class EmployeeMapper {

    private final ExpenseClaimMapper expenseClaimMapper;

    public Employee mapToEntity(EmployeeRequestDto requestDto, Department department, Employee manager) {
        Employee employee = new Employee();
        employee.setFirstName(requestDto.firstName());
        employee.setLastName(requestDto.lastName());
        employee.setEmail(requestDto.email());

        employee.setEmployeeRole(
                requestDto.employeeRole() != null ? EmployeeRole.valueOf(requestDto.employeeRole().toUpperCase()) : null
        );

        employee.setDepartment(department);
        employee.setManager(manager);
        return employee;
    }

    public SingleEmployeeResponseDto mapToSingleResponseDto(Employee employee) {

        String fullName = employee.getFirstName() + " " + employee.getLastName();

        List<MultipleExpenseClaimResponseDto> claims = MapperUtil
                .mapList(employee.getExpenseClaims(), expenseClaimMapper::mapToMultipleResponseDto);


        List<MultipleEmployeeResponseDto> employees = new ArrayList<>();
        if (employee.getEmployeeRole() == EmployeeRole.MANAGER) {
            employees = MapperUtil
                    .mapList(employee.getReportingEmployees(), this::mapToMultipleResponseDto);
        }
        Long managerId = employee.getManager() != null ? employee.getManager().getId() : null;

        return new SingleEmployeeResponseDto(
                employee.getId(),
                fullName,
                employee.getDepartment().getId(),
                employee.getEmployeeRole(),
                managerId,
                claims,
                employees
        );
    }

    public MultipleEmployeeResponseDto mapToMultipleResponseDto(Employee employee){
        String name = employee.getFirstName() + " " + employee.getLastName();
        return new MultipleEmployeeResponseDto(
                employee.getId(),
                name,
                employee.getEmployeeRole(),
                employee.getEmail()
        );
    }
}