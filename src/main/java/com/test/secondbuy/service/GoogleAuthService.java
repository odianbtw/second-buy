package com.test.secondbuy.service;

import com.test.secondbuy.entity.UserAccount;
import com.test.secondbuy.security.AuthToken;
import org.springframework.stereotype.Service;


@Service
public class GoogleAuthService implements AuthService{
    @Override
    public UserAccount register(UserAccount userAccount) {
        return null;
    }

    @Override
    public AuthToken login(UserAccount userAccount) {
        return null;
    }
}
