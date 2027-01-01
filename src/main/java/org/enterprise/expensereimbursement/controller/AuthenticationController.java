package org.enterprise.expensereimbursement.controller;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.entity.AuthCredentials;
import org.enterprise.expensereimbursement.service.AuthCredentialsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

/**
 * @author muhammad-awais
 * @version 1.0.0
 * */

@RestController
@RequestMapping("/api/{version}/authenticate")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthCredentialsService credentialsService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/token")
    public ResponseEntity<CsrfToken> getCsrfToken(CsrfToken csrfToken){
        return ResponseEntity.ok(csrfToken);
    }

    @PostMapping(value = "/create", version = "1.0")
    public ResponseEntity<String> register(@RequestBody @NotNull AuthCredentials credentials){
        credentials.setPassword(passwordEncoder.encode(credentials.getPassword()));
        credentialsService.save(credentials);
        return new ResponseEntity<>("User Registered Successfully", HttpStatus.CREATED);
    }
}
