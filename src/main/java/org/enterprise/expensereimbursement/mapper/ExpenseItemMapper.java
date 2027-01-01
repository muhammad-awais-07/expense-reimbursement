package org.enterprise.expensereimbursement.mapper;

import lombok.NoArgsConstructor;
import org.enterprise.expensereimbursement.dto.request.ExpenseItemRequestDto;
import org.enterprise.expensereimbursement.dto.response.MultipleExpenseItemResponseDto;
import org.enterprise.expensereimbursement.dto.response.SingleExpenseItemResponseDto;
import org.enterprise.expensereimbursement.entity.ExpenseItem;
import org.springframework.stereotype.Component;

@Component
@NoArgsConstructor
public class ExpenseItemMapper {

    public ExpenseItem mapToEntity(ExpenseItemRequestDto requestDto){
        ExpenseItem expenseItem = new ExpenseItem();
        expenseItem.setCategory(requestDto.category());
        expenseItem.setAmount(requestDto.amount());
        expenseItem.setReceiptUrl(requestDto.receiptUrl());
        expenseItem.setDescription(requestDto.description());
        expenseItem.setExpenseDate(requestDto.expenseDate());
        return expenseItem;
    }

    public SingleExpenseItemResponseDto mapToSingleResponseDto(ExpenseItem expenseItem){
        return new SingleExpenseItemResponseDto(
                expenseItem.getId(),
                expenseItem.getCategory(),
                expenseItem.getAmount(),
                expenseItem.getReceiptUrl(),
                expenseItem.getExpenseDate()
        );
    }

    public MultipleExpenseItemResponseDto mapToMultipleResponseDto(ExpenseItem expenseItem){
        return new MultipleExpenseItemResponseDto(
          expenseItem.getId(),
          expenseItem.getAmount(),
          expenseItem.getReceiptUrl()
        );
    }
}
