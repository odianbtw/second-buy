package com.test.secondbuy.service;

import com.test.secondbuy.security.AuthToken;

public interface TokenExchangeService {
    String createExchangeKey(AuthToken authToken);
    AuthToken getAuthToken(String key);
}
