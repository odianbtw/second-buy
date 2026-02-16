package com.test.secondbuy.unit.service;

import com.test.secondbuy.entity.UserAccount;
import com.test.secondbuy.entity.UserRole;
import com.test.secondbuy.exception.NotFoundException;
import com.test.secondbuy.repository.UserAccountRepository;
import com.test.secondbuy.service.DefaultUserService;
import com.test.secondbuy.service.IdGenerator;
import com.test.secondbuy.service.UserAccountChangeValidator;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DefaultUserServiceTest {

    private final UserAccountRepository userAccountRepository = mock();
    private final Clock clock = mock();
    private final IdGenerator idGenerator = mock();
    private final UserAccountChangeValidator userAccountChangeValidator = mock();

    private static final UUID USER_ID = UUID.randomUUID();
    private static final String USER_NAME = "user";
    private static final String USER_EMAIL = "user@gmail.com";
    private static final String PASSWORD = "password";
    private static final Instant INSTANT = Instant.parse("2024-01-01T00:00:00Z");

    private final DefaultUserService defaultUserService = new DefaultUserService(
            userAccountRepository,
            clock,
            idGenerator,
            userAccountChangeValidator
    );

    @Test
    void shouldReturnUserAccountById() {
        // given
        final var expected = createUserAccount();
        when(userAccountRepository.findById(USER_ID)).thenReturn(Optional.of(expected));

        // when
        final var actual = defaultUserService.findById(USER_ID);

        // then
        assertEquals(expected, actual);
        verify(userAccountRepository).findById(USER_ID);
    }

    @Test
    void shouldThrowExceptionFindUserAccountById() {
        // given
        when(userAccountRepository.findById(USER_ID)).thenReturn(Optional.empty());

        // when + then
        assertThrows(NotFoundException.class, () -> defaultUserService.findById(USER_ID));
        verify(userAccountRepository).findById(USER_ID);
    }

    @Test
    void shouldReturnUserAccountByUsername() {
        // given
        final var user = createUserAccount();
        final var expected = Optional.of(user);
        when(userAccountRepository.findByUsername(USER_NAME)).thenReturn(Optional.of(user));

        // when
        final var actual = defaultUserService.findByUsername(USER_NAME);

        // then
        assertEquals(expected, actual);
        verify(userAccountRepository).findByUsername(USER_NAME);
    }

    @Test
    void shouldReturnUserAccountByEmail() {
        // given
        final var user = createUserAccount();
        final var expected = Optional.of(user);
        when(userAccountRepository.findUserByEmail(USER_EMAIL)).thenReturn(Optional.of(user));

        // when
        final var actual = defaultUserService.findByEmail(USER_EMAIL);

        // then
        assertEquals(expected, actual);
        verify(userAccountRepository).findUserByEmail(USER_EMAIL);
    }

    @Test
    void shouldReturnUserAccountWhenSave() {
        // given
        final var user = createUserAccountWithoutId();
        final var expected = createSavedUserAccount();
        when(idGenerator.generateUuid()).thenReturn(USER_ID);
        when(clock.instant()).thenReturn(INSTANT);
        when(userAccountRepository.save(user)).thenReturn(expected);

        // when
        final var actual = defaultUserService.save(user);

        // then
        assertEquals(expected, actual);
        verify(idGenerator).generateUuid();
        verify(clock).instant();
        verify(userAccountRepository).save(user);
    }

    @Test
    void shouldNotThrowExceptionWhenUpdate() {
        // given
        final var user = createUserAccountForUpdate();
        final var existingUser = createUserAccount();
        when(userAccountRepository.findById(USER_ID)).thenReturn(Optional.of(existingUser));
        doNothing().when(userAccountChangeValidator).validate(existingUser, user);
        when(clock.instant()).thenReturn(INSTANT);

        // when + then
        assertDoesNotThrow(() -> defaultUserService.update(user));
        verify(userAccountRepository).findById(USER_ID);
        verify(userAccountChangeValidator).validate(existingUser, user);
        verify(clock).instant();
    }

    @Test
    void shouldThrowExceptionWhenUpdate() {
        // given
        final var user = createUserAccountForUpdate();
        when(userAccountRepository.findById(USER_ID)).thenReturn(Optional.empty());

        // when + then
        assertThrows(NotFoundException.class, () -> defaultUserService.update(user));
        verify(userAccountRepository).findById(USER_ID);
    }

    private UserAccount createUserAccount() {
        return UserAccount.builder()
                .id(USER_ID)
                .username(USER_NAME)
                .password(PASSWORD)
                .email(USER_EMAIL)
                .build();
    }

    private UserAccount createUserAccountWithoutId() {
        return UserAccount.builder()
                .username(USER_NAME)
                .build();
    }

    private UserAccount createSavedUserAccount() {
        return UserAccount.builder()
                .username(USER_NAME)
                .id(USER_ID)
                .userRole(UserRole.USER)
                .createdAt(INSTANT)
                .build();
    }

    private UserAccount createUserAccountForUpdate() {
        return UserAccount.builder()
                .id(USER_ID)
                .build();
    }
}
