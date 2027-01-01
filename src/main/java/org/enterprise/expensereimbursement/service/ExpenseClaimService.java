package org.enterprise.expensereimbursement.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.annotation.Auditable;
import org.enterprise.expensereimbursement.annotation.TrackExecutionTime;
import org.enterprise.expensereimbursement.constant.ClaimStatus;
import org.enterprise.expensereimbursement.dto.patch.ExpenseClaimPatchRequest;
import org.enterprise.expensereimbursement.dto.request.ExpenseClaimRequestDto;
import org.enterprise.expensereimbursement.dto.response.MultipleExpenseClaimResponseDto;
import org.enterprise.expensereimbursement.dto.response.SingleExpenseClaimResponseDto;
import org.enterprise.expensereimbursement.entity.*;
import org.enterprise.expensereimbursement.exception.InvalidEntityStateException;
import org.enterprise.expensereimbursement.exception.ResourceNotAllowedException;
import org.enterprise.expensereimbursement.exception.ResourceNotFoundException;
import org.enterprise.expensereimbursement.mapper.ExpenseClaimMapper;
import org.enterprise.expensereimbursement.repository.DepartmentRepository;
import org.enterprise.expensereimbursement.repository.EmployeeRepository;
import org.enterprise.expensereimbursement.repository.ExpenseClaimRepository;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ExpenseClaimService {

    private final ExpenseClaimRepository claimRepository;
    private final ExpenseClaimMapper expenseClaimMapper;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    @PersistenceContext
    private final EntityManager entityManager;

    @Transactional
    public SingleExpenseClaimResponseDto createClaim(ExpenseClaimRequestDto expenseClaim) {
        /*
        * For each new claim it must have its:
        * * employee
        * * department
        * * approval records [optional]
        * */
        Long departmentId = expenseClaim.departmentId();
        Long employeeId = expenseClaim.employeeId();

        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", String.valueOf(departmentId)));
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", String.valueOf(employeeId)));

        ExpenseClaim claim = expenseClaimMapper.mapToEntity(expenseClaim, employee, department);
        claim.setStatus(ClaimStatus.DRAFT);
        claim.setClaimNumber(claim.generateClaimNumber());

        if(claim.getExpenseItems() != null && !claim.getExpenseItems().isEmpty()){
            BigDecimal totalAmount = claim.getExpenseItems().stream()
                    .map(item -> item.getAmount() != null ? item.getAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            claim.setTotalAmount(totalAmount);
        } else if (claim.getExpenseItems() != null){
            throw new ResourceNotAllowedException(
                    "Claim cannot be created with empty \"List<ExpenseItems>\"", "ExpenseClaim", "List<ExpenseItems>");
        } else {
            throw new ResourceNotAllowedException("ExpenseClaim", "List<ExpenseItems>");
        }
        claim.setApprovalRecords(new ArrayList<>());
        claimRepository.save(claim);
        return expenseClaimMapper.mapToSingleResponseDto(claim);
    }


    /**
     * <p>
     *     Find the claim by specific "ClaimId" provided in method
     *     parameters. It executes "Two Queries".
     *     <ul>
     *         <li>Fetches claim items</li>
     *         <li>Fetches records of managed entity "claim"</li>
     *     </ul>
     * </p>
     * @param id "Claim ID"
     * @return SingleExpenseClaimResponseDto
     * */
    @TrackExecutionTime
    @Transactional(readOnly = true)
    public SingleExpenseClaimResponseDto getClaimById(Long id){

        // QUERY 01: fetch claim with items first
        claimRepository.findClaimWithItemsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ExpenseClaim", "id", String.valueOf(id)));

        // Query 02: fetch the claim with its records
        ExpenseClaim claimWithRecordsAndItems = claimRepository.findClaimWithRecordById(id);
        return expenseClaimMapper.mapToSingleResponseDto(claimWithRecordsAndItems);
    }

    @TrackExecutionTime
    @Transactional(readOnly = true)
    public List<MultipleExpenseClaimResponseDto> getAllClaims() {
        return claimRepository.fetchClaimsWithItems().stream()
                .map(expenseClaimMapper::mapToMultipleResponseDto)
                .toList();
    }

    /**
     * Deletes the expense_claim by its ID.
     * <p>
     *     There are few major problems that needs careful handling! We could do this in three approaches:
     *     <ul>
     *         <li>JPA managed deletion</li>
     *         <li>JPQL bulk operation</li>
     *         <li>delegate to database cascade</li>
     *     </ul>
     *
     * While each has its own problems! JPA managed deletion, causes single delete command for each associated entity. If
     * the claim has 100 items, then 100 separate delete queries are fired away!
     * </p>
     * <p>
     *  While JPQL bypasses the JPA PC, causing inconsistency. It might look like that we can fix it using @Modifying with
     *  "flush and clear" set to automaticallyTrue. However, that results in complete loss of PC managed entities. If the claim is
     *  loaded alongside other entities, then all entities are cleared from PC. We need targeted careful detachment
     * </p>
     * <p>
     *  The database level cascade also bypasses the JPA PC, resulting in PC inconsistency with database. We can't manage the PC
     *  here as we could do with JPQL using "@Modifying"
     * </p>
     * <p>
     * Therefore, we are fetching the entity, if it exists, then we bulk delete the claim and its
     * associated entities. However, if they are also initialized we need to clear them up. So we clear
     * them separately using direct call to "entity manager", and clear the entity itself from PC at last.
     * </p>
     * <p>
     *     <strong>However, be noted that, that doesn't guarantee the complete synchronization in every scenario.</strong>
     *     The reason is simple, because if an associated entity say ExpenseItem which is part of claim who is to be deleted,
     *     is independently loaded, Then since the collection's item and already loaded both point to same object. The item
     *     will be detached. That might not be the case, if the collection is uninitialized, and the entity is independently
     *     loaded. So we can still have PC inconsistency with database
     * </p>
     * @param claimId claimId of specific claim to be deleted
     * */
    @Auditable(target = "ExpenseClaim", targetId = "#claimId")
    @Transactional
    public void deleteById(Long claimId){
        // Query - 01, check the existence of record first, if so then load it!
        Optional<ExpenseClaim> claim = claimRepository.findById(claimId);
        if (claim.isEmpty()) {
            throw new ResourceNotFoundException("ExpenseClaim", "Id", String.valueOf(claimId));
        } else if(claim.get().getStatus() != ClaimStatus.DRAFT){
            throw new InvalidEntityStateException("Resource Cannot Be Deleted Due to Invalid State",
                    "ClaimStatus="+claim.get().getStatus());
        } else {
            // Query - 02, safe delete the claim and its items and records
            claimRepository.deleteClaimById(claimId);

            // clear up the PC
            boolean isExpenseItemCollectionInitialized = Hibernate.isInitialized(claim.get().getExpenseItems());
            boolean isApprovalRecordCollectionInitialized = Hibernate.isInitialized(claim.get().getApprovalRecords());

            if (isExpenseItemCollectionInitialized) {
                for (ExpenseItem it : claim.get().getExpenseItems())
                    entityManager.detach(it);
            }
            if (isApprovalRecordCollectionInitialized){
                for(ApprovalRecord rec: claim.get().getApprovalRecords())
                    entityManager.detach(rec);
            }
            entityManager.detach(claim.get());
        }
    }

    @Auditable(target = "ExpenseClaim", targetId = "#claimId")
    @Transactional
    public SingleExpenseClaimResponseDto updateClaim(Long claimId, ExpenseClaimPatchRequest req){
        Optional<ExpenseClaim> claim = claimRepository.findById(claimId);
        if (claim.isEmpty())
            throw new ResourceNotFoundException("ExpenseClaim", "Id", String.valueOf(claimId));

        Optional<String> title = req.getTitle().isPresent() ? req.getTitle() : Optional.empty();
        if (title.isPresent() && !claim.get().getTitle().equals(title.get()))
            claim.get().setTitle(title.get());

        Optional<String> description = req.getDescription().isPresent() ? req.getDescription() : Optional.empty();
        if (description.isPresent() && !claim.get().getDescription().equals(description.get()))
            claim.get().setDescription(description.get());
        return expenseClaimMapper.mapToSingleResponseDto(claim.get());
    }
}
