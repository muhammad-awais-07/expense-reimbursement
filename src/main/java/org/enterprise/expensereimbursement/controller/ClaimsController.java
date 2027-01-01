package org.enterprise.expensereimbursement.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.dto.patch.ExpenseClaimPatchRequest;
import org.enterprise.expensereimbursement.dto.request.ExpenseClaimRequestDto;
import org.enterprise.expensereimbursement.dto.response.MultipleExpenseClaimResponseDto;
import org.enterprise.expensereimbursement.dto.response.SingleExpenseClaimResponseDto;
import org.enterprise.expensereimbursement.service.ExpenseClaimService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author muhammad-awais
 * @version 1.0.0
 * */

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/{version}/claims")
public class ClaimsController {

    private final ExpenseClaimService expenseClaimService;

   @GetMapping(value = "/{claimId}", version = "1.0")
   public ResponseEntity<SingleExpenseClaimResponseDto> getClaimById(
           @PathVariable(value = "claimId") @NotNull Long id){
        SingleExpenseClaimResponseDto expenseClaim = expenseClaimService.getClaimById(id);
        return ResponseEntity.ok(expenseClaim);
    }

    @GetMapping(value = "/all", version = "1.0")
    public ResponseEntity<List<MultipleExpenseClaimResponseDto>> getAllClaims(){
        List<MultipleExpenseClaimResponseDto> response = expenseClaimService.getAllClaims();
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/create", version = "1.0")
    public ResponseEntity<SingleExpenseClaimResponseDto> createClaim(
            @RequestBody @NotNull @Valid ExpenseClaimRequestDto claim) {
        SingleExpenseClaimResponseDto expenseClaim = expenseClaimService.createClaim(claim);
        return ResponseEntity.status(HttpStatus.CREATED).body(expenseClaim);
    }

    @DeleteMapping(value = "/{claimId}", version = "1.0")
    public ResponseEntity<Void> deleteClaimById(
            @PathVariable(value = "claimId") @NotNull Long id){
        expenseClaimService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping(value = "/{claimId}", version = "1.0")
    public ResponseEntity<SingleExpenseClaimResponseDto> updateClaimById(
            @PathVariable(value = "claimId") @NotNull Long id,
            @RequestBody @NotNull @Valid ExpenseClaimPatchRequest req){
        SingleExpenseClaimResponseDto updatedClaim = expenseClaimService.updateClaim(id, req);
        return ResponseEntity.status(HttpStatus.OK).body(updatedClaim);
    }
}
