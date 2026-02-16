package com.test.secondbuy.service;

import com.test.secondbuy.entity.UserAccount;
import com.test.secondbuy.entity.UserAccountVerificationToken;
import com.test.secondbuy.entity.UserStatus;
import com.test.secondbuy.exception.NotFoundException;
import com.test.secondbuy.repository.UserAccountVerificationTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Transactional
public class DefaultVerificationService implements VerificationService {

    private final UserAccountVerificationTokenRepository tokenRepository;
    private final RandomTokenGenerator randomTokenGenerator;
    private final UserService userService;
    private final EmailService emailService;
    private final Clock clock;

    @Override
    public void createUserAccountVerificationToken(UserAccount userAccount) {
        final var user = userService.findUserMe(userAccount);
        final var expirationDate = clock.instant().plus(60, ChronoUnit.MINUTES);
        final var token = UserAccountVerificationToken.builder()
                .token(randomTokenGenerator.generate(64))
                .userAccount(user)
                .used(false)
                .expirationDate(expirationDate)
                .createdAt(clock.instant())
                .build();
        tokenRepository.save(token);
        emailService.sendMessage(user.getEmail(), "SOME");
    }

    @Override
    public void verifyAccount(String token) {
        final var verificationToken = tokenRepository.findValidToken(token, clock.instant())
                .orElseThrow(() -> new NotFoundException("Provided token doesn't exist or was used."));
        final var user = verificationToken.getUserAccount();
        user.setUserStatus(UserStatus.VERIFIED);
        user.setUpdatedAt(clock.instant());
        verificationToken.setUsed(true);
        verificationToken.setUpdatedAt(clock.instant());
    }
}
