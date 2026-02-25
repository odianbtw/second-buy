package com.test.secondbuy.security;

import com.test.secondbuy.mapper.UserMapper;
import com.test.secondbuy.repository.UserAccountRepository;
import com.test.secondbuy.service.AuthService;
import com.test.secondbuy.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;


@Component
@Slf4j
public class GoogleOAuth2UserProcessingStrategy implements OAuth2UserProcessingStrategy {

    private final UserService userService;
    private final UserMapper userMapper;
    private final AuthService authService;

    public GoogleOAuth2UserProcessingStrategy(
            UserService userService,
            UserMapper userMapper,
            @Qualifier("googleAuthService") AuthService authService
    ) {
        this.userService = userService;
        this.userMapper = userMapper;
        this.authService = authService;
    }

    @Transactional
    @Override
    public AuthToken process(OAuth2User user) {
        log.info("Processing Google OAuth2 user");
        String email = user.getAttribute("email");
        String login = user.getAttribute("sub");
        if (email == null || login == null) {
            throw new IllegalStateException("Missing required GitHub user attributes.");
        }
        var userAccount = userService.findByEmail(email).orElse(null);
        if (Objects.isNull(userAccount)) {
            userAccount = authService.register(userMapper.githubOAuthToUserAccount(user));
        }
        return authService.login(userAccount);
    }
}
