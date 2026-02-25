package com.test.secondbuy.security;

import com.test.secondbuy.entity.UserAccount;

public interface AccessTokenGenerator {
    String generateAccessToken(UserAccount account);
    String generateRefreshToken(UserAccount account);
}
