package org.enterprise.expensereimbursement.service;

import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.dto.request.ApprovalRecordRequestDto;
import org.enterprise.expensereimbursement.dto.response.ApprovalRecordResponseDto;
import org.enterprise.expensereimbursement.entity.ApprovalRecord;
import org.enterprise.expensereimbursement.entity.Employee;
import org.enterprise.expensereimbursement.entity.ExpenseClaim;
import org.enterprise.expensereimbursement.exception.ResourceNotFoundException;
import org.enterprise.expensereimbursement.mapper.ApprovalRecordMapper;
import org.enterprise.expensereimbursement.repository.ApprovalRecordRepository;
import org.enterprise.expensereimbursement.repository.EmployeeRepository;
import org.enterprise.expensereimbursement.repository.ExpenseClaimRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ApprovalRecordService {

    private final ApprovalRecordRepository approvalRecordRepository;
    private final ApprovalRecordMapper approvalRecordMapper;
    private final ExpenseClaimRepository expenseClaimRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional
    public ApprovalRecordResponseDto createRecord(ApprovalRecordRequestDto request){

        Long claimId = request.claimId();
        Long managerId = request.managerId();

        Employee employee = employeeRepository.findById(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", String.valueOf(managerId)));

        ExpenseClaim claim = expenseClaimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("ExpenseClaim", "id", String.valueOf(claimId)));

        ApprovalRecord rec = approvalRecordMapper.mapToEntity(employee, claim);
        approvalRecordRepository.save(rec);
        return approvalRecordMapper.mapToResponseDto(rec);
    }

    @Transactional(readOnly = true)
    public ApprovalRecordResponseDto getRecordById(Long id){
        return approvalRecordRepository.findById(id)
                .map(approvalRecordMapper::mapToResponseDto)
                .orElseThrow(() -> new ResourceNotFoundException("ApprovalRecord", "id", String.valueOf(id)));
    }
}
