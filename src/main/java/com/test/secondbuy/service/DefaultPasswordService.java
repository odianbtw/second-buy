package com.test.secondbuy.service;

import com.test.secondbuy.entity.UserAccount;
import com.test.secondbuy.exception.BadRequestException;
import com.test.secondbuy.exception.NotFoundException;
import com.test.secondbuy.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@RequiredArgsConstructor
@Service
public class DefaultPasswordService implements PasswordService {

    private final PasswordEncoder passwordEncoder;
    private final UserAccountRepository userRepository;

    @Override
    public void changePassword(UserAccount user, String currentPassword, String newPassword) {
        final var userAccount = userRepository.findById(user.getId())
                .orElseThrow(() -> new NotFoundException("Cannot find user with provided id."));
        if (passwordEncoder.matches(currentPassword, userAccount.getPassword())) {
            userAccount.setPassword(passwordEncoder.encode(newPassword));
        } else {
            throw new BadRequestException("Incorrect old password.");
        }
    }
}
