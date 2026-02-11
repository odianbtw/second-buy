package com.test.secondbuy.service;

import com.test.secondbuy.entity.AuthProvider;
import com.test.secondbuy.entity.UserAccount;
import com.test.secondbuy.entity.UserStatus;
import com.test.secondbuy.security.AuthToken;
import com.test.secondbuy.security.AuthTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;

@RequiredArgsConstructor
@Service
public class GithubAuthService implements AuthService {
    private final AuthTokenService authTokenService;
    private final UserService userService;
    private final Clock clock;

    @Override
    public UserAccount register(UserAccount userAccount) {
        userAccount.setAuthProvider(AuthProvider.GITHUB);
        userAccount.setUserStatus(UserStatus.VERIFIED);
        return userService.save(userAccount);
    }

    @Override
    public AuthToken login(UserAccount userAccount) {
        userAccount.setLastLoginAt(clock.instant());
        return authTokenService.generateByUserAccount(userAccount);
    }
}
