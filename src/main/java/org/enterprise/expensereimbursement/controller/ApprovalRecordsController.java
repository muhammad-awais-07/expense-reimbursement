package org.enterprise.expensereimbursement.controller;

import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.dto.response.ApprovalRecordResponseDto;
import org.enterprise.expensereimbursement.service.ApprovalRecordService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * @author muhammad-awais
 * @version 1.0.0
 * */

@RestController
@RequestMapping("/api/{version}/records")
@RequiredArgsConstructor
public class ApprovalRecordsController {

    private final ApprovalRecordService approvalRecordService;

    @GetMapping(value = "/{rec_id}", version = "1.0")
    public ResponseEntity<ApprovalRecordResponseDto> getRecordById(@PathVariable(value = "rec_id")  Long recordId){
        ApprovalRecordResponseDto response = approvalRecordService.getRecordById(recordId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping(value = "/create", version = "1.0")
    public ResponseEntity<ApprovalRecordResponseDto> createRecord(){
        return new ResponseEntity<>(HttpStatus.CREATED);
    }
}
