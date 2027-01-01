package org.enterprise.expensereimbursement.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.dto.request.DepartmentRequestDto;
import org.enterprise.expensereimbursement.dto.response.MultipleDepartmentResponseDto;
import org.enterprise.expensereimbursement.dto.response.SingleDepartmentResponseDto;
import org.enterprise.expensereimbursement.entity.Department;
import org.enterprise.expensereimbursement.entity.DepartmentBudget;
import org.enterprise.expensereimbursement.entity.Employee;
import org.enterprise.expensereimbursement.entity.ExpenseClaim;
import org.enterprise.expensereimbursement.exception.DuplicateResourceException;
import org.enterprise.expensereimbursement.exception.ResourceNotFoundException;
import org.enterprise.expensereimbursement.mapper.DepartmentMapper;
import org.enterprise.expensereimbursement.repository.DepartmentBudgetRepository;
import org.enterprise.expensereimbursement.repository.DepartmentRepository;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    private final DepartmentBudgetRepository departmentBudgetRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public SingleDepartmentResponseDto createDepartment(@NonNull DepartmentRequestDto requestDto){
       Department department = departmentMapper.mapToEntity(requestDto);

       department.setCode(department.getCode().trim().toUpperCase());
       department.setName(department.getName().trim().toUpperCase());

       boolean isCodeExist = departmentRepository.existsDepartmentByCode(department.getCode());
        if (isCodeExist) {
            throw new DuplicateResourceException("Department", "code", department.getCode());
        }

       boolean isNameExist = departmentRepository.existsDepartmentByName(department.getName());
        if (isNameExist) {
           throw new DuplicateResourceException("Department", "name", department.getName());
        }

       // A new department might not have any employees, unless set
       department.setEmployees(new ArrayList<>());
       // A new department might not have any budgets of its fiscal year, as its a new department
       department.setBudgets(new ArrayList<>());
       // A new department might not have any claims as well
       department.setExpenseClaims(new ArrayList<>());
       departmentRepository.save(department);

       return departmentMapper.mapToSingleResponseDto(department);
    }

    @Transactional(readOnly = true)
    public SingleDepartmentResponseDto getDepartmentById(Long id){
        // Query - 01 fetch department with employees
        Department department = departmentRepository.findByIdWithEmployees(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "Id", String.valueOf(id)));

        // Query - 02 fetch budgets of department
        List<DepartmentBudget> budgets = departmentBudgetRepository
                .getDepartmentBudgetsByDepartmentId(id);

        return departmentMapper.mapToSingleResponseDto(department, budgets);
    }

    @Transactional(readOnly = true)
    public List<MultipleDepartmentResponseDto> getAllDepartments(){
        List<MultipleDepartmentResponseDto> departments = departmentRepository.findAllDepartments();
        if (departments.isEmpty())
            return List.of();
        else
            return departments;
    }

    @Transactional
    public void deleteById(Long id){
        Optional<Department> department = departmentRepository.findById(id);
        if (department.isEmpty())
            throw new ResourceNotFoundException("Department", "Id", String.valueOf(id));
        departmentRepository.deleteDeptById(id);

        boolean isBudgetsInitialized = Hibernate.isInitialized(department.get().getBudgets());
        boolean isClaimsInitialized = Hibernate.isInitialized(department.get().getExpenseClaims());
        boolean isEmployeesInitialized = Hibernate.isInitialized(department.get().getEmployees());

        if (isBudgetsInitialized){
            for (DepartmentBudget bg : department.get().getBudgets())
                entityManager.detach(bg);
        }

        if (isClaimsInitialized){
            for(ExpenseClaim clm : department.get().getExpenseClaims())
                entityManager.detach(clm);
        }

        if (isEmployeesInitialized){
            for(Employee emp : department.get().getEmployees())
                entityManager.detach(emp);
        }
        entityManager.detach(department.get());
    }
}
