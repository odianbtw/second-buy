package com.test.secondbuy.controller;

import com.test.secondbuy.dto.CreateUserAccountRequestV1;
import com.test.secondbuy.dto.ExchangeTokensResponseV1;
import com.test.secondbuy.dto.LoginRequestV1;
import com.test.secondbuy.dto.LoginResponseV1;
import com.test.secondbuy.entity.UserAccount;
import com.test.secondbuy.mapper.UserMapper;
import com.test.secondbuy.service.AuthService;
import com.test.secondbuy.service.TokenExchangeService;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;


@Slf4j
@RestController
public class AuthController implements AuthApi {

    private final TokenExchangeService tokenExchangeService;
    private final AuthService authService;
    private final UserMapper userMapper;

    public AuthController(
            @Qualifier("defaultTokenExchangeService") TokenExchangeService tokenExchangeService,
            @Qualifier("defaultAuthService") AuthService authService,
            UserMapper userMapper
    ) {
        this.tokenExchangeService = tokenExchangeService;
        this.authService = authService;
        this.userMapper = userMapper;
    }

    @Override
    public ResponseEntity<ExchangeTokensResponseV1> getTokenViaExchangeKeyV1(String key) {
        final var token = tokenExchangeService.getAuthToken(key);
        final var response = new ExchangeTokensResponseV1(token.accessToken(), token.refreshToken());
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<Void> registerV1(CreateUserAccountRequestV1 createUserAccountRequestV1) {
        authService.register(
                userMapper.toUserAccountFromCreateUserAccountRequestV1(createUserAccountRequestV1)
        );
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Override
    public ResponseEntity<LoginResponseV1> loginV1(LoginRequestV1 loginRequestV1) {
        final var token = authService.login(
                userMapper.toUserAccountFromLoginRequestV1(loginRequestV1)
        );
        final var response = new LoginResponseV1(token.accessToken(), token.refreshToken());
        return ResponseEntity.ok(response);
    }
}
