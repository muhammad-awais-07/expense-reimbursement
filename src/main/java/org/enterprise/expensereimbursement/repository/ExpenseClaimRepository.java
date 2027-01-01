package org.enterprise.expensereimbursement.repository;

import org.enterprise.expensereimbursement.entity.ExpenseClaim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ExpenseClaimRepository extends JpaRepository<ExpenseClaim, Long> {

    @Query(
    """
     SELECT ec FROM ExpenseClaim ec LEFT JOIN FETCH ec.expenseItems WHERE ec in :claims
    """)
    List<ExpenseClaim> fetchClaimsWithItems(@Param("claims") List<ExpenseClaim> claims);

    @Query(
    """
    SELECT ec FROM ExpenseClaim ec LEFT JOIN FETCH ec.expenseItems
    """)
    List<ExpenseClaim> fetchClaimsWithItems();

    @Query(
    """
    SELECT ec FROM ExpenseClaim ec LEFT JOIN FETCH ec.expenseItems WHERE ec.id = :claimId
    """)
    Optional<ExpenseClaim> findClaimWithItemsById(@Param("claimId") Long id);

    @Query(
    """
    SELECT ec FROM ExpenseClaim ec LEFT JOIN FETCH ec.approvalRecords WHERE ec.id = :claimId
    """)
    ExpenseClaim findClaimWithRecordById(@Param("claimId") Long id);

    @Modifying
    @Query(
    """
    DELETE FROM ExpenseClaim ec
    WHERE ec.id = :claimId
    """)
    void deleteClaimById(@Param("claimId") Long id);
}
