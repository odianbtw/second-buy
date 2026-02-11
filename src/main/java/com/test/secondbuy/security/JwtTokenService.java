package com.test.secondbuy.security;

import com.test.secondbuy.entity.UserAccount;
import com.test.secondbuy.entity.UserRole;
import com.test.secondbuy.exception.UnauthorizedAccessException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtTokenService implements AuthTokenService {

    private final AccessTokenGenerator tokenGenerator;
    private final Key key;

    @Override
    public AuthToken generateByUserAccount(UserAccount account) {
        final var accessToken = tokenGenerator.generateAccessToken(account);
        final var refreshToken = tokenGenerator.generateRefreshToken(account);
        return new AuthToken(
                accessToken,
                refreshToken
        );
    }

    @Override
    public AuthToken refreshToken(String refreshToken) {
        Claims claims = parse(refreshToken);

        var user = UserAccount.builder()
                .id(UUID.fromString(claims.getSubject()))
                .userRole(UserRole.valueOf(claims.get("role", String.class)))
                .build();

        return new AuthToken(
                tokenGenerator.generateAccessToken(user),
                tokenGenerator.generateRefreshToken(user)
        );
    }

    @Override
    public UserAccount getUserAccountFromToken(String token) {
        Claims claims = parse(token);

        return UserAccount.builder()
                .id(UUID.fromString(claims.getSubject()))
                .userRole(UserRole.valueOf(claims.get("role", String.class)))
                .build();
    }

    private Claims parse(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (JwtException | IllegalArgumentException e) {
            throw new UnauthorizedAccessException("Invalid authentication token.");
        }
    }
}
