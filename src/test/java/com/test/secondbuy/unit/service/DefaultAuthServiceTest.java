package com.test.secondbuy.unit.service;

import com.test.secondbuy.entity.AuthProvider;
import com.test.secondbuy.entity.UserAccount;
import com.test.secondbuy.entity.UserStatus;
import com.test.secondbuy.exception.NotFoundException;
import com.test.secondbuy.security.AuthToken;
import com.test.secondbuy.security.AuthTokenService;
import com.test.secondbuy.service.DefaultAuthService;
import com.test.secondbuy.service.UserService;
import com.test.secondbuy.service.VerificationService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class DefaultAuthServiceTest {

    private final UserService userService = mock();
    private final PasswordEncoder passwordEncoder = mock();
    private final VerificationService verificationService = mock();
    private final AuthTokenService authTokenService = mock();
    private final Clock clock = mock();

    private final DefaultAuthService authService = new DefaultAuthService(
            userService,
            passwordEncoder,
            verificationService,
            authTokenService,
            clock
    );

    private static final UUID USER_ID = UUID.randomUUID();
    private static final String USERNAME = "user";
    private static final String RAW_PASSWORD = "password";
    private static final String ENCODED_PASSWORD = "encoded";
    private static final Instant INSTANT = Instant.parse("2024-01-01T00:00:00Z");


    @Test
    void shouldRegisterUserSuccessfully() {
        // given
        final var user = createUserWithRawPassword();
        final var savedUser = createSavedUser();

        when(passwordEncoder.encode(RAW_PASSWORD)).thenReturn(ENCODED_PASSWORD);
        when(userService.save(user)).thenReturn(savedUser);

        // when
        final var result = authService.register(user);

        // then
        assertEquals(savedUser, result);
        assertEquals(AuthProvider.LOCAL, user.getAuthProvider());
        assertEquals(UserStatus.PENDING_VERIFICATION, user.getUserStatus());
        assertEquals(ENCODED_PASSWORD, user.getPassword());

        verify(passwordEncoder).encode(RAW_PASSWORD);
        verify(userService).save(user);
        verify(verificationService).createUserAccountVerificationToken(savedUser);
    }


    @Test
    void shouldLoginSuccessfully() {
        // given
        final var loginRequest = createLoginRequest();
        final var existingUser = createUserWithEncodedPassword();
        final var token = mock(AuthToken.class);

        when(userService.findByUsername(USERNAME))
                .thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches(RAW_PASSWORD, ENCODED_PASSWORD))
                .thenReturn(true);
        when(authTokenService.generateByUserAccount(existingUser))
                .thenReturn(token);
        when(clock.instant()).thenReturn(INSTANT);

        // when
        final var result = authService.login(loginRequest);

        // then
        assertEquals(token, result);
        assertEquals(INSTANT, existingUser.getLastLoginAt());

        verify(userService).findByUsername(USERNAME);
        verify(passwordEncoder).matches(RAW_PASSWORD, ENCODED_PASSWORD);
        verify(authTokenService).generateByUserAccount(existingUser);
        verify(clock).instant();
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        // given
        final var loginRequest = createLoginRequest();
        when(userService.findByUsername(USERNAME))
                .thenReturn(Optional.empty());

        // when + then
        assertThrows(NotFoundException.class,
                () -> authService.login(loginRequest));

        verify(userService).findByUsername(USERNAME);
        verifyNoInteractions(passwordEncoder, authTokenService);
    }

    @Test
    void shouldThrowExceptionWhenPasswordIsWrong() {
        // given
        final var loginRequest = createLoginRequest();
        final var existingUser = createUserWithEncodedPassword();

        when(userService.findByUsername(USERNAME))
                .thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches(RAW_PASSWORD, ENCODED_PASSWORD))
                .thenReturn(false);

        // when + then
        assertThrows(NotFoundException.class,
                () -> authService.login(loginRequest));

        verify(userService).findByUsername(USERNAME);
        verify(passwordEncoder).matches(RAW_PASSWORD, ENCODED_PASSWORD);
        verifyNoInteractions(authTokenService);
    }


    private UserAccount createUserWithRawPassword() {
        return UserAccount.builder()
                .username(USERNAME)
                .password(RAW_PASSWORD)
                .build();
    }

    private UserAccount createSavedUser() {
        return UserAccount.builder()
                .id(USER_ID)
                .username(USERNAME)
                .password(ENCODED_PASSWORD)
                .build();
    }

    private UserAccount createLoginRequest() {
        return UserAccount.builder()
                .username(USERNAME)
                .password(RAW_PASSWORD)
                .build();
    }

    private UserAccount createUserWithEncodedPassword() {
        return UserAccount.builder()
                .id(USER_ID)
                .username(USERNAME)
                .password(ENCODED_PASSWORD)
                .build();
    }
}
