package com.test.secondbuy.unit.service;

import com.test.secondbuy.entity.AuthProvider;
import com.test.secondbuy.entity.UserAccount;
import com.test.secondbuy.entity.UserStatus;
import com.test.secondbuy.security.AuthToken;
import com.test.secondbuy.security.AuthTokenService;
import com.test.secondbuy.service.GithubAuthService;
import com.test.secondbuy.service.UserService;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class GithubAuthServiceTest {

    private final AuthTokenService authTokenService = mock();
    private final UserService userService = mock();
    private final Clock clock = mock();

    private final GithubAuthService githubAuthService =
            new GithubAuthService(authTokenService, userService, clock);

    private static final UUID USER_ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2024-01-01T00:00:00Z");


    @Test
    void shouldRegisterGithubUser() {
        // given
        final var user = createUser();
        final var savedUser = createSavedUser();

        when(userService.save(user)).thenReturn(savedUser);

        // when
        final var result = githubAuthService.register(user);

        // then
        assertEquals(savedUser, result);
        assertEquals(AuthProvider.GITHUB, user.getAuthProvider());
        assertEquals(UserStatus.VERIFIED, user.getUserStatus());

        verify(userService).save(user);
        verifyNoInteractions(authTokenService, clock);
    }


    @Test
    void shouldLoginGithubUser() {
        // given
        final var user = createSavedUser();
        final var token = mock(AuthToken.class);

        when(clock.instant()).thenReturn(NOW);
        when(authTokenService.generateByUserAccount(user)).thenReturn(token);

        // when
        final var result = githubAuthService.login(user);

        // then
        assertEquals(token, result);
        assertEquals(NOW, user.getLastLoginAt());

        verify(clock).instant();
        verify(authTokenService).generateByUserAccount(user);
        verifyNoInteractions(userService);
    }


    private UserAccount createUser() {
        return UserAccount.builder()
                .username("githubUser")
                .build();
    }

    private UserAccount createSavedUser() {
        return UserAccount.builder()
                .id(USER_ID)
                .username("githubUser")
                .build();
    }
}
