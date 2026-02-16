package com.test.secondbuy.controller;

import com.test.secondbuy.dto.ChangePasswordRequestV1;
import com.test.secondbuy.dto.ChangeUserMeDataV1;
import com.test.secondbuy.dto.GetUserMeResponseV1;
import com.test.secondbuy.mapper.UserMapper;
import com.test.secondbuy.service.PasswordService;
import com.test.secondbuy.service.UserService;
import com.test.secondbuy.service.VerificationService;
import com.test.secondbuy.util.AuthenticationHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserController implements UsersApi{

    private final UserService userService;
    private final PasswordService passwordService;
    private final UserMapper userMapper;
    private final AuthenticationHelper authenticationHelper;
    private final VerificationService verificationService;

    @Override
    public ResponseEntity<GetUserMeResponseV1> getUserMeV1() {
        final var authenticatedUser = authenticationHelper.getCurrentUser();
        final var user = userService.findUserMe(authenticatedUser);
        final var response = userMapper.toGetUserMeResponseV1(user);
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<Void> patchChangeUserMePasswordV1(
            ChangePasswordRequestV1 changePasswordRequestV1
    ) {
        final var userMe = authenticationHelper.getCurrentUser();
        passwordService.changePassword(
                userMe,
                changePasswordRequestV1.getOldPassword(),
                changePasswordRequestV1.getNewPassword()
        );
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Override
    public ResponseEntity<Void> patchChangeUserMeDataV1(ChangeUserMeDataV1 changeUserMeDataV1) {
        final var authenticatedUser = authenticationHelper.getCurrentUser();
        authenticatedUser.setUsername(changeUserMeDataV1.getUsername());
        authenticatedUser.setEmail(changeUserMeDataV1.getEmail());
        authenticatedUser.setAvatarUrl(changeUserMeDataV1.getAvatarUrl());
        userService.update(authenticatedUser);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Override
    public ResponseEntity<Void> getVerifyUserAccountV1(String key) {
        verificationService.verifyAccount(key);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> postUserMeVerifyV1() {
        final var authenticated = authenticationHelper.getCurrentUser();
        verificationService.createUserAccountVerificationToken(authenticated);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
