package com.test.secondbuy.service;

import com.test.secondbuy.security.AuthToken;

import java.time.Instant;

public record ExchangeData(
        AuthToken authToken,
        Instant expiresAt
) {
}
