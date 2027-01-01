package org.enterprise.expensereimbursement.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author muhammad-awais
 * */

@RestController
@RequestMapping(path = "/api/{version}/health")
public class Health {

    @GetMapping(path = "/check")
    public ResponseEntity<String> getHealth() {
        return new ResponseEntity<>("Application is Working", HttpStatus.OK);
    }
}
