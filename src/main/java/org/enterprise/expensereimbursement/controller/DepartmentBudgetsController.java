package org.enterprise.expensereimbursement.controller;

import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.dto.request.DepartmentBudgetsRequestDto;
import org.enterprise.expensereimbursement.dto.response.DepartmentBudgetsResponseDto;
import org.enterprise.expensereimbursement.service.DepartmentBudgetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * @author muhammad-awais
 * @version 1.0.0
 * */

@RestController
@RequestMapping("/api/{version}/budgets")
@RequiredArgsConstructor
public class DepartmentBudgetsController {

    private final DepartmentBudgetService departmentBudgetService;

    @PostMapping(value = "/create", version = "1.0")
    public ResponseEntity<DepartmentBudgetsResponseDto> createBudget(@RequestBody DepartmentBudgetsRequestDto budget){
        DepartmentBudgetsResponseDto response = departmentBudgetService.createBudget(budget);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping(value = "/{budgetId}", version = "1.0")
    public ResponseEntity<DepartmentBudgetsResponseDto> getBudget(@PathVariable(value = "budgetId") Long id){
        DepartmentBudgetsResponseDto response = departmentBudgetService.getBudgetById(id);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
