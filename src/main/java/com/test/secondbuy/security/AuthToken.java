package com.test.secondbuy.security;

public record AuthToken(
        String accessToken,
        String refreshToken
) {
}