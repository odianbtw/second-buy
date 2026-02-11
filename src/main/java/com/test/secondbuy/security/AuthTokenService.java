package com.test.secondbuy.security;

import com.test.secondbuy.entity.UserAccount;

public interface AuthTokenService {
    AuthToken generateByUserAccount(UserAccount account);
    AuthToken refreshToken(String refreshToken);
    UserAccount getUserAccountFromToken(String token);
}
