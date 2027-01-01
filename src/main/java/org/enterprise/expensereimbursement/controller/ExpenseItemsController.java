package org.enterprise.expensereimbursement.controller;

import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.dto.response.SingleExpenseItemResponseDto;
import org.enterprise.expensereimbursement.service.ExpenseItemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author muhammad-awais
 * @version 1.0.0
 * */

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/{version}/items")
public class ExpenseItemsController {

    private final ExpenseItemService expenseItemService;

    @GetMapping(value = "/{item_id}", version = "1.0")
    public ResponseEntity<SingleExpenseItemResponseDto> getItemById(@PathVariable (value = "item_id") Long id){
        SingleExpenseItemResponseDto expenseItem = expenseItemService.getExpenseItemById(id);
        return new ResponseEntity<>(expenseItem, HttpStatus.OK);
    }
}
