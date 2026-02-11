package com.test.secondbuy.service;

import com.test.secondbuy.entity.UserAccount;
import com.test.secondbuy.security.AuthToken;

public interface AuthService {
    UserAccount register(UserAccount userAccount);
    AuthToken login(UserAccount userAccount);
}
