package org.enterprise.expensereimbursement.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.dto.request.EmployeeRequestDto;
import org.enterprise.expensereimbursement.dto.response.MultipleEmployeeResponseDto;
import org.enterprise.expensereimbursement.dto.response.SingleEmployeeResponseDto;
import org.enterprise.expensereimbursement.service.EmployeeService;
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
@RequestMapping("/api/{version}/employees")
public class EmployeesController {

    private final EmployeeService employeeService;

    @GetMapping(value = "/all/{id}", version = "1.0")
    public ResponseEntity<List<MultipleEmployeeResponseDto>> getEmployees(
            @PathVariable(value = "id") @NotNull Long departmentId){
        List<MultipleEmployeeResponseDto> employee = employeeService.getAllEmployees(departmentId);
        return new ResponseEntity<>(employee, HttpStatus.OK);
    }

    @GetMapping(value = "/{employeeId}", version = "1.0")
    public ResponseEntity<SingleEmployeeResponseDto> getEmployeeById(
            @PathVariable (value = "employeeId") @NotNull Long id){
        SingleEmployeeResponseDto employee = employeeService.getEmployeeById(id);
        return new ResponseEntity<>(employee, HttpStatus.OK);
    }

    @PostMapping(value = "/create", version = "1.0")
    public ResponseEntity<SingleEmployeeResponseDto> createEmployee(
            @RequestBody @NotNull @Valid EmployeeRequestDto employee){
        SingleEmployeeResponseDto response = employeeService.createEmployee(employee);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

}
