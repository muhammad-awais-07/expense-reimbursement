package org.enterprise.expensereimbursement.mapper;

import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.dto.request.ExpenseClaimRequestDto;
import org.enterprise.expensereimbursement.dto.response.ApprovalRecordResponseDto;
import org.enterprise.expensereimbursement.dto.response.MultipleExpenseClaimResponseDto;
import org.enterprise.expensereimbursement.dto.response.MultipleExpenseItemResponseDto;
import org.enterprise.expensereimbursement.dto.response.SingleExpenseClaimResponseDto;
import org.enterprise.expensereimbursement.entity.*;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ExpenseClaimMapper {

    private final ExpenseItemMapper expenseItemMapper;
    private final ApprovalRecordMapper approvalRecordMapper;

    public ExpenseClaim mapToEntity(
            ExpenseClaimRequestDto requestDto,
            Employee employee,
            Department department){
        ExpenseClaim expenseClaim = new ExpenseClaim();
        expenseClaim.setTitle(requestDto.title());
        expenseClaim.setDescription(requestDto.description());
        expenseClaim.setEmployee(employee);
        expenseClaim.setDepartment(department);

        List<ExpenseItem> expenseItems = MapperUtil.mapList(requestDto.expenseItems(), expenseItemMapper::mapToEntity);
        expenseClaim.setExpenseItems(expenseItems);
        return expenseClaim;
    }


    public SingleExpenseClaimResponseDto mapToSingleResponseDto(ExpenseClaim expenseClaim){

        List<MultipleExpenseItemResponseDto> expenseItemsResponseDtoList =
                MapperUtil.mapList(expenseClaim.getExpenseItems(), expenseItemMapper::mapToMultipleResponseDto);
        List<ApprovalRecordResponseDto> approvalRecordResponseDtoList =
                MapperUtil.mapList(expenseClaim.getApprovalRecords(), approvalRecordMapper::mapToResponseDto);

        return new SingleExpenseClaimResponseDto(
                expenseClaim.getId(),
                expenseClaim.getTitle(),
                expenseClaim.getDescription(),
                expenseClaim.getEmployee().getId(),
                expenseClaim.getClaimNumber(),
                expenseClaim.getTotalAmount(),
                expenseClaim.getStatus(),
                expenseClaim.getSubmittedAt(),
                expenseItemsResponseDtoList,
                approvalRecordResponseDtoList
        );
    }

    public MultipleExpenseClaimResponseDto mapToMultipleResponseDto(ExpenseClaim expenseClaim){
        return new MultipleExpenseClaimResponseDto(
                expenseClaim.getId(),
                expenseClaim.getClaimNumber(),
                expenseClaim.getTotalAmount(),
                expenseClaim.getStatus()
        );
    }
}