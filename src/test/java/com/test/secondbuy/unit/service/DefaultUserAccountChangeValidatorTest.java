package com.test.secondbuy.unit.service;

import com.test.secondbuy.entity.UserAccount;
import com.test.secondbuy.exception.DataConflictException;
import com.test.secondbuy.service.DefaultUserAccountChangeValidator;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

class DefaultUserAccountChangeValidatorTest {

    private static final Duration COOLDOWN = Duration.ofDays(10);
    private static final Instant NOW = Instant.parse("2024-01-20T00:00:00Z");

    private final Clock clock = mock(Clock.class);

    private final DefaultUserAccountChangeValidator validator =
            new DefaultUserAccountChangeValidator(clock, COOLDOWN);


    @Test
    void shouldUpdateEmailAndAvatarWhenChanged() {
        // given
        UserAccount current = createUser("old", "old@mail.com", "oldAvatar", null);
        UserAccount updated = createUser("old", "new@mail.com", "newAvatar", null);

        // when
        validator.validate(current, updated);

        // then
        assertEquals("new@mail.com", current.getEmail());
        assertEquals("newAvatar", current.getAvatarUrl());
    }


    @Test
    void shouldDoNothingWhenUsernameNotChanged() {
        // given
        UserAccount current = createUser("same", null, null, null);
        UserAccount updated = createUser("same", null, null, null);

        // when
        validator.validate(current, updated);

        // then
        assertEquals("same", current.getUsername());
        assertNull(current.getUsernameChangedAt());
        verifyNoInteractions(clock);
    }

    @Test
    void shouldUpdateUsernameWhenNeverChangedBefore() {
        // given
        when(clock.instant()).thenReturn(NOW);

        UserAccount current = createUser("old", null, null, null);
        UserAccount updated = createUser("new", null, null, null);

        // when
        validator.validate(current, updated);

        // then
        assertEquals("new", current.getUsername());
        assertEquals(NOW, current.getUsernameChangedAt());
        verify(clock).instant();
    }

    @Test
    void shouldThrowExceptionWhenCooldownNotExpired() {
        // given
        Instant lastChanged = NOW.minus(5, ChronoUnit.DAYS);
        when(clock.instant()).thenReturn(NOW);

        UserAccount current = createUser("old", null, null, lastChanged);
        UserAccount updated = createUser("new", null, null, null);

        // when + then
        assertThrows(DataConflictException.class, () ->
                validator.validate(current, updated)
        );

        verify(clock, times(2)).instant();
    }

    @Test
    void shouldAllowUsernameChangeWhenCooldownExpired() {
        // given
        Instant lastChanged = NOW.minus(15, ChronoUnit.DAYS);
        when(clock.instant()).thenReturn(NOW);

        UserAccount current = createUser("old", null, null, lastChanged);
        UserAccount updated = createUser("new", null, null, null);

        // when
        validator.validate(current, updated);

        assertEquals("old", current.getUsername());
    }


    private UserAccount createUser(
            String username,
            String email,
            String avatar,
            Instant usernameChangedAt
    ) {
        return UserAccount.builder()
                .username(username)
                .email(email)
                .avatarUrl(avatar)
                .usernameChangedAt(usernameChangedAt)
                .build();
    }
}
