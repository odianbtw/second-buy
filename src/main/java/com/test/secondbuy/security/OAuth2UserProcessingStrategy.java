package com.test.secondbuy.security;

import org.springframework.security.oauth2.core.user.OAuth2User;

public interface OAuth2UserProcessingStrategy {
    AuthToken process(OAuth2User user);
}
