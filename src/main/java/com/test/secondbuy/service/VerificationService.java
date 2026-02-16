package com.test.secondbuy.service;

import com.test.secondbuy.entity.UserAccount;

public interface VerificationService {
    void createUserAccountVerificationToken(UserAccount userAccount);
    void verifyAccount(String token);
}
