package org.enterprise.expensereimbursement.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.entity.AuthCredentials;
import org.enterprise.expensereimbursement.repository.AuthCredentialsRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Validated
@Service
@RequiredArgsConstructor
public class AuthCredentialsService implements UserDetailsService {

    private final AuthCredentialsRepository authCredentialsRepository;

    @Transactional
    public UserDetails save(@NotNull @Valid AuthCredentials credentials){
        return authCredentialsRepository.save(credentials);
    }

    @Override
    public AuthCredentials loadUserByUsername(String username) throws UsernameNotFoundException {
        return authCredentialsRepository.findByUserName(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found!"));
    }
}
