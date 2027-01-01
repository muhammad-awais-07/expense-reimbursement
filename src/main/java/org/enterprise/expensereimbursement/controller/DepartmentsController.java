package org.enterprise.expensereimbursement.controller;

import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.dto.request.DepartmentRequestDto;
import org.enterprise.expensereimbursement.dto.response.MultipleDepartmentResponseDto;
import org.enterprise.expensereimbursement.dto.response.SingleDepartmentResponseDto;
import org.enterprise.expensereimbursement.service.DepartmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author muhammad-awais
 * @version 1.0.0
 * */

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/{version}/departments")
public class DepartmentsController {

    private final DepartmentService departmentService;

    @GetMapping(value = "/all", version = "1.0")
    public ResponseEntity<List<MultipleDepartmentResponseDto>> getAllDepartments(){
        List<MultipleDepartmentResponseDto> departments = departmentService.getAllDepartments();
        return new ResponseEntity<>(departments, HttpStatus.OK);
    }

    @GetMapping(value = "/{departmentId}", version = "1.0")
    public ResponseEntity<SingleDepartmentResponseDto> getDepartmentById(@PathVariable (value = "departmentId") Long id){
        SingleDepartmentResponseDto department = departmentService.getDepartmentById(id);
        return new ResponseEntity<>(department, HttpStatus.OK);
    }

    @PostMapping(value = "/create", version = "1.0")
    public ResponseEntity<SingleDepartmentResponseDto> createDepartment(@RequestBody DepartmentRequestDto department){
        SingleDepartmentResponseDto response = departmentService.createDepartment(department);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @DeleteMapping(value = "/{deptId}", version = "1.0")
    public ResponseEntity<Void> deleteDepartmentById(@PathVariable(value = "deptId") Long id){
        departmentService.deleteById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
