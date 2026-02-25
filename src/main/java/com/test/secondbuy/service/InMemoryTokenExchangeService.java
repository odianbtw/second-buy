package com.test.secondbuy.service;


import com.test.secondbuy.exception.NotFoundException;
import com.test.secondbuy.security.AuthToken;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class InMemoryTokenExchangeService implements TokenExchangeService {
    private final Map<String, ExchangeData> storage;
    private final RandomTokenGenerator tokenGenerator;
    private final Clock clock;

    public String createExchangeKey(AuthToken authToken) {
        final var exchangeData = new ExchangeData(
                authToken,
                clock.instant().plusSeconds(60)
        );
        final var key = tokenGenerator.generate(64);
        storage.put(key, exchangeData);
        return key;
    }


    public AuthToken getAuthToken(String key) {
        final var exchangeData = storage.get(key);
        if (exchangeData != null && exchangeData.expiresAt().isAfter(clock.instant())) {
            return exchangeData.authToken();
        } else {
            throw new NotFoundException("Couldn't find auth token with provided exchange key.");
        }
    }
}
