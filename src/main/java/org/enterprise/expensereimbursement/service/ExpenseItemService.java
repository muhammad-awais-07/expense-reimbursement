package org.enterprise.expensereimbursement.service;

import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.dto.response.SingleExpenseItemResponseDto;
import org.enterprise.expensereimbursement.exception.ResourceNotFoundException;
import org.enterprise.expensereimbursement.repository.ExpenseItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExpenseItemService {

    private final ExpenseItemRepository expenseItemRepository;

    @Transactional(readOnly = true)
    public SingleExpenseItemResponseDto getExpenseItemById(Long id){
        return expenseItemRepository.findItemById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ExpenseItem", "Id", String.valueOf(id)));
   }
}
