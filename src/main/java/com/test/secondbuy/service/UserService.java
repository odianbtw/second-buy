package com.test.secondbuy.service;


import com.test.secondbuy.entity.UserAccount;

import java.util.Optional;
import java.util.UUID;

public interface UserService {
    UserAccount findUserMe(UserAccount me);
    UserAccount findById(UUID id);
    Optional<UserAccount> findByUsername(String username);
    Optional<UserAccount> findByEmail(String email);
    UserAccount save(UserAccount userAccount);
    void update(UserAccount user);
}
