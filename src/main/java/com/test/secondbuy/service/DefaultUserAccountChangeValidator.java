package com.test.secondbuy.service;

import com.test.secondbuy.entity.UserAccount;
import com.test.secondbuy.exception.DataConflictException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Objects;


@Service
public class DefaultUserAccountChangeValidator implements UserAccountChangeValidator{

    private final Clock clock;
    private final Duration usernameChangeCooldown;

    public DefaultUserAccountChangeValidator(
            Clock clock,
            @Qualifier("usernameChangeCooldown") Duration usernameChangeCooldown
    ) {
        this.clock = clock;
        this.usernameChangeCooldown = usernameChangeCooldown;
    }

    @Override
    public void validate(UserAccount current, UserAccount updated) {
        updateUserDataIfChanged(current, updated);
    }

    private void updateUserDataIfChanged(UserAccount currentUser, UserAccount newUser){
        if (!Objects.equals(currentUser.getEmail(), newUser.getEmail())) {
            currentUser.setEmail(newUser.getEmail());
        }
        if (!Objects.equals(currentUser.getAvatarUrl(), newUser.getAvatarUrl())) {
            currentUser.setAvatarUrl(newUser.getAvatarUrl());
        }
        updateUsernameIfChanged(currentUser, newUser.getUsername());
    }


    private void updateUsernameIfChanged(UserAccount currentUser, String newUsername) {
        if (Objects.equals(currentUser.getUsername(), newUsername)) {
            return;
        }

        final var lastChanged = currentUser.getUsernameChangedAt();
        if (lastChanged == null) {
            currentUser.setUsername(newUsername);
            currentUser.setUsernameChangedAt(clock.instant());
            return;
        }

        final var cooldownEnd = lastChanged.plus(usernameChangeCooldown);
        if (clock.instant().isBefore(cooldownEnd)) {
            long daysRemaining = ChronoUnit.DAYS.between(clock.instant(), cooldownEnd);
            throw new DataConflictException(
                    String.format("Username cannot be changed for %d more days", daysRemaining)
            );
        }
    }
}
