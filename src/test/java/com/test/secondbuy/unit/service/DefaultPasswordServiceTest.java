package com.test.secondbuy.unit.service;

import com.test.secondbuy.entity.UserAccount;
import com.test.secondbuy.exception.BadRequestException;
import com.test.secondbuy.exception.NotFoundException;
import com.test.secondbuy.repository.UserAccountRepository;
import com.test.secondbuy.service.DefaultPasswordService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DefaultPasswordServiceTest {

    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final UserAccountRepository userRepository = mock(UserAccountRepository.class);

    private final DefaultPasswordService passwordService =
            new DefaultPasswordService(passwordEncoder, userRepository);

    private static final UUID USER_ID = UUID.randomUUID();
    private static final String CURRENT_PASSWORD = "oldPass";
    private static final String ENCODED_CURRENT_PASSWORD = "encodedOldPass";
    private static final String NEW_PASSWORD = "newPass";
    private static final String ENCODED_NEW_PASSWORD = "encodedNewPass";

    @Test
    void shouldChangePasswordSuccessfully() {
        // given
        final var user = createUserWithId();
        final var existingUser = createExistingUser();

        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches(CURRENT_PASSWORD, ENCODED_CURRENT_PASSWORD)).thenReturn(true);
        when(passwordEncoder.encode(NEW_PASSWORD)).thenReturn(ENCODED_NEW_PASSWORD);

        // when
        assertDoesNotThrow(() ->
                passwordService.changePassword(user, CURRENT_PASSWORD, NEW_PASSWORD)
        );

        // then
        verify(userRepository).findById(USER_ID);
        verify(passwordEncoder).matches(CURRENT_PASSWORD, ENCODED_CURRENT_PASSWORD);
        verify(passwordEncoder).encode(NEW_PASSWORD);

        assertEquals(ENCODED_NEW_PASSWORD, existingUser.getPassword());
    }

    @Test
    void shouldThrowNotFoundExceptionWhenUserNotExists() {
        // given
        final var user = createUserWithId();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        // when + then
        assertThrows(NotFoundException.class, () ->
                passwordService.changePassword(user, CURRENT_PASSWORD, NEW_PASSWORD)
        );

        verify(userRepository).findById(USER_ID);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void shouldThrowBadRequestExceptionWhenOldPasswordIncorrect() {
        // given
        final var user = createUserWithId();
        final var existingUser = createExistingUser();

        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches(CURRENT_PASSWORD, ENCODED_CURRENT_PASSWORD)).thenReturn(false);

        // when + then
        assertThrows(BadRequestException.class, () ->
                passwordService.changePassword(user, CURRENT_PASSWORD, NEW_PASSWORD)
        );

        verify(userRepository).findById(USER_ID);
        verify(passwordEncoder).matches(CURRENT_PASSWORD, ENCODED_CURRENT_PASSWORD);
        verify(passwordEncoder, never()).encode(any());
    }


    private UserAccount createUserWithId() {
        return UserAccount.builder()
                .id(USER_ID)
                .build();
    }

    private UserAccount createExistingUser() {
        return UserAccount.builder()
                .id(USER_ID)
                .password(ENCODED_CURRENT_PASSWORD)
                .build();
    }
}