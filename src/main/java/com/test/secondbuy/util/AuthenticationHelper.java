package com.test.secondbuy.util;

import com.test.secondbuy.entity.UserAccount;
import com.test.secondbuy.exception.UnauthorizedAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AuthenticationHelper {

    public UserAccount getCurrentUser() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .map(Authentication::getPrincipal)
                .filter(UserAccount.class::isInstance)
                .map(UserAccount.class::cast)
                .orElseThrow(() -> new UnauthorizedAccessException("User not authenticated."));
    }
}
