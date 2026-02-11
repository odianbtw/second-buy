package com.test.secondbuy.service;

import com.test.secondbuy.exception.NotFoundException;
import com.test.secondbuy.security.AuthToken;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;


@Slf4j
@Service
public class DefaultTokenExchangeService implements TokenExchangeService {
    private final Duration EXCHANGE_TTL;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RandomTokenGenerator tokenGenerator;

    public DefaultTokenExchangeService(
            @Qualifier("ttlDuration") Duration exchangeTtl,
            RedisTemplate<String, Object> redisTemplate,
            RandomTokenGenerator tokenGenerator
    ) {
        EXCHANGE_TTL = exchangeTtl;
        this.redisTemplate = redisTemplate;
        this.tokenGenerator = tokenGenerator;
    }

    @Override
    public String createExchangeKey(AuthToken authToken) {
        String key = tokenGenerator.generate(64);

        redisTemplate.opsForValue().set(
                buildKey(key),
                authToken,
                EXCHANGE_TTL
        );

        log.debug("Created exchange key {} with TTL {}", key, EXCHANGE_TTL);
        return key;
    }

    @Override
    public AuthToken getAuthToken(String key) {
        Object value = redisTemplate.opsForValue().getAndDelete(buildKey(key));

        if (value == null) {
            throw new NotFoundException(
                    "Couldn't find auth token with provided exchange key."
            );
        }
        return (AuthToken) value;
    }

    private String buildKey(String key) {
        return "token-exchange:" + key;
    }
}
