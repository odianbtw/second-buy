package com.test.secondbuy.service;

import com.test.secondbuy.entity.AuthProvider;
import com.test.secondbuy.entity.UserAccount;
import com.test.secondbuy.entity.UserStatus;
import com.test.secondbuy.exception.NotFoundException;
import com.test.secondbuy.security.AuthToken;
import com.test.secondbuy.security.AuthTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Objects;


@Service
@RequiredArgsConstructor
@Transactional
public class DefaultAuthService implements AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final VerificationService verificationService;
    private final AuthTokenService authTokenService;
    private final Clock clock;


    @Override
    public UserAccount register(UserAccount userAccount) {
        userAccount.setAuthProvider(AuthProvider.LOCAL);
        userAccount.setUserStatus(UserStatus.PENDING_VERIFICATION);
        userAccount.setPassword(
                passwordEncoder.encode(userAccount.getPassword())
        );
        final var user =  userService.save(userAccount);
        verificationService.createUserAccountVerificationToken(user);
        return user;
    }

    @Override
    public AuthToken login(UserAccount userAccount) {
        final var user = userService.findByUsername(userAccount.getUsername()).orElse(null);
        if (Objects.nonNull(user) && passwordEncoder.matches(userAccount.getPassword(), user.getPassword())) {
            final var token = authTokenService.generateByUserAccount(user);
            user.setLastLoginAt(clock.instant());
            return token;
        } else {
            throw new NotFoundException("Wrong credentials.");
        }
    }
}
