package org.enterprise.expensereimbursement.repository;

import org.enterprise.expensereimbursement.entity.AuthCredentials;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AuthCredentialsRepository extends JpaRepository<AuthCredentials, Long> {

    Optional<AuthCredentials> findByUserName(String userName);
}
