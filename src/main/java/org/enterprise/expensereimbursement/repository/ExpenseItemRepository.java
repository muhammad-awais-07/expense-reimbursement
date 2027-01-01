package org.enterprise.expensereimbursement.repository;

import org.enterprise.expensereimbursement.dto.response.SingleExpenseItemResponseDto;
import org.enterprise.expensereimbursement.entity.ExpenseItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface ExpenseItemRepository extends JpaRepository<ExpenseItem, Long> {

    @Query(
     """
     SELECT new org.enterprise.expensereimbursement.dto.response.SingleExpenseItemResponseDto(
     ei.id, ei.category, ei.amount, ei.receiptUrl, ei.expenseDate) FROM ExpenseItem ei
     Where ei.id = :eiId
     """)
    Optional<SingleExpenseItemResponseDto> findItemById(@Param("eiId") Long id);
}
