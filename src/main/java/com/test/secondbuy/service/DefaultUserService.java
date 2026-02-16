package com.test.secondbuy.service;

import com.test.secondbuy.entity.UserAccount;
import com.test.secondbuy.entity.UserRole;
import com.test.secondbuy.exception.NotFoundException;
import com.test.secondbuy.repository.UserAccountRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Optional;
import java.util.UUID;

@Component
@Transactional
public class DefaultUserService implements UserService {

    private final UserAccountRepository userRepository;
    private final Clock clock;
    private final IdGenerator idGenerator;
    private final UserAccountChangeValidator userAccountChangeValidator;

    public DefaultUserService(
            UserAccountRepository userRepository,
            Clock clock,
            IdGenerator idGenerator,
            UserAccountChangeValidator userAccountChangeValidator
    ) {
        this.userRepository = userRepository;
        this.clock = clock;
        this.idGenerator = idGenerator;
        this.userAccountChangeValidator = userAccountChangeValidator;
    }

    @Override
    public UserAccount findUserMe(UserAccount me) {
        return findById(me.getId());
    }

    @Override
    public UserAccount findById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cannot find user with provided id."));
    }

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public Optional<UserAccount> findByEmail(String email) {
        return userRepository.findUserByEmail(email);
    }

    @Override
    public UserAccount save(UserAccount userAccount) {
        userAccount.setId(idGenerator.generateUuid());
        userAccount.setUserRole(UserRole.USER);
        userAccount.setCreatedAt(clock.instant());
        return userRepository.save(userAccount);
    }


    @Override
    public void update(UserAccount user) {
        final var userAccount = userRepository.findById(user.getId())
                .orElseThrow(() -> new NotFoundException("Cannot find user with provided id."));
        userAccountChangeValidator.validate(userAccount, user);
        userAccount.setUpdatedAt(clock.instant());
    }

}