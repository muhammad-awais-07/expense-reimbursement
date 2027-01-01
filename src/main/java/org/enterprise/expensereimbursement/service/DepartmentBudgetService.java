package org.enterprise.expensereimbursement.service;

import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.dto.request.DepartmentBudgetsRequestDto;
import org.enterprise.expensereimbursement.dto.response.DepartmentBudgetsResponseDto;
import org.enterprise.expensereimbursement.entity.Department;
import org.enterprise.expensereimbursement.entity.DepartmentBudget;
import org.enterprise.expensereimbursement.exception.ResourceNotFoundException;
import org.enterprise.expensereimbursement.mapper.DepartmentBudgetMapper;
import org.enterprise.expensereimbursement.repository.DepartmentBudgetRepository;
import org.enterprise.expensereimbursement.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DepartmentBudgetService {

    private final DepartmentBudgetMapper departmentBudgetMapper;
    private final DepartmentBudgetRepository departmentBudgetRepository;
    private final DepartmentRepository departmentRepository;

    @Transactional
    public DepartmentBudgetsResponseDto createBudget(DepartmentBudgetsRequestDto request){
        Long departmentId = request.departmentId();
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", String.valueOf(departmentId)));

        DepartmentBudget budget = departmentBudgetMapper.mapToEntity(request, department);
        departmentBudgetRepository.save(budget);
        return departmentBudgetMapper.mapToResponseDto(budget);
    }

    @Transactional(readOnly = true)
    public DepartmentBudgetsResponseDto getBudgetById(Long id){
        return departmentBudgetRepository.findById(id)
                .map(departmentBudgetMapper::mapToResponseDto)
                .orElseThrow(() -> new ResourceNotFoundException("DepartmentBudget", "id", String.valueOf(id)));
    }
}
