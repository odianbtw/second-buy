package com.test.secondbuy.unit.service;

import com.test.secondbuy.exception.NotFoundException;
import com.test.secondbuy.security.AuthToken;
import com.test.secondbuy.service.DefaultTokenExchangeService;
import com.test.secondbuy.service.RandomTokenGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class DefaultTokenExchangeServiceTest {

    private static final Duration TTL = Duration.ofMinutes(5);
    private static final String RAW_KEY = "rawKey";
    private static final String GENERATED_KEY = "generatedKey";
    private static final String REDIS_KEY = "token-exchange:" + GENERATED_KEY;

    private final RedisTemplate<String, Object> redisTemplate = mock();
    private final ValueOperations<String, Object> valueOperations = mock();
    private final RandomTokenGenerator tokenGenerator = mock();

    private final DefaultTokenExchangeService tokenExchangeService =
            new DefaultTokenExchangeService(
                    TTL,
                    redisTemplate,
                    tokenGenerator
            );


    @Test
    void shouldCreateExchangeKeyAndStoreTokenInRedis() {
        // given
        final var authToken = mock(AuthToken.class);

        when(tokenGenerator.generate(64)).thenReturn(GENERATED_KEY);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // when
        final var result = tokenExchangeService.createExchangeKey(authToken);

        // then
        assertEquals(GENERATED_KEY, result);

        verify(tokenGenerator).generate(64);
        verify(redisTemplate).opsForValue();
        verify(valueOperations).set(
                REDIS_KEY,
                authToken,
                TTL
        );
    }


    @Test
    void shouldReturnAuthTokenAndDeleteKey() {
        // given
        final var authToken = mock(AuthToken.class);

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.getAndDelete(REDIS_KEY)).thenReturn(authToken);

        // when
        final var result = tokenExchangeService.getAuthToken(GENERATED_KEY);

        // then
        assertEquals(authToken, result);

        verify(redisTemplate).opsForValue();
        verify(valueOperations).getAndDelete(REDIS_KEY);
    }

    @Test
    void shouldThrowExceptionWhenExchangeKeyNotFound() {
        // given
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.getAndDelete(REDIS_KEY)).thenReturn(null);

        // when + then
        assertThrows(NotFoundException.class, () ->
                tokenExchangeService.getAuthToken(GENERATED_KEY)
        );

        verify(redisTemplate).opsForValue();
        verify(valueOperations).getAndDelete(REDIS_KEY);
    }
}
