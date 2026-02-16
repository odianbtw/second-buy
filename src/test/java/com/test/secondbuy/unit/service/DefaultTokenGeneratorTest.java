package com.test.secondbuy.unit.service;

import com.test.secondbuy.service.DefaultTokenGenerator;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class DefaultTokenGeneratorTest {

    private final SecureRandom secureRandom = mock(SecureRandom.class);
    private final DefaultTokenGenerator tokenGenerator =
            new DefaultTokenGenerator(secureRandom);

    private static final String CHARSET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    @Test
    void shouldGenerateTokenWithCorrectLength() {
        // given
        int length = 5;

        // always return index 0 -> 'A'
        when(secureRandom.nextInt(CHARSET.length())).thenReturn(0);

        // when
        String result = tokenGenerator.generate(length);

        // then
        assertEquals(length, result.length());
        assertEquals("AAAAA", result);

        verify(secureRandom, times(length))
                .nextInt(CHARSET.length());
    }

    @Test
    void shouldGenerateExpectedCharactersBasedOnSecureRandomIndexes() {
        // given
        int length = 3;

        // return specific indexes
        when(secureRandom.nextInt(CHARSET.length()))
                .thenReturn(0, 1, 2); // A, B, C

        // when
        String result = tokenGenerator.generate(length);

        // then
        assertEquals("ABC", result);
        verify(secureRandom, times(length))
                .nextInt(CHARSET.length());
    }

    @Test
    void shouldGenerateEmptyStringWhenLengthZero() {
        // when
        String result = tokenGenerator.generate(0);

        // then
        assertTrue(result.isEmpty());
        verifyNoInteractions(secureRandom);
    }
}
