package com.test.secondbuy.repository;

import com.test.secondbuy.entity.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserAccountRepository extends JpaRepository<UserAccount, UUID> {
    Optional<UserAccount> findUserByEmail(String email);
    Optional<UserAccount> findByUsername(String username);
}
