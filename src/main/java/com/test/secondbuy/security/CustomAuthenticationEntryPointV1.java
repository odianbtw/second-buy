package com.test.secondbuy.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.test.secondbuy.dto.DefaultErrorResponseV1;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Clock;
import java.time.ZoneOffset;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationEntryPointV1 implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;
    private final Clock clock;

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        final var defaultError = new DefaultErrorResponseV1();
        defaultError.setStatusCode(401);
        defaultError.setMessage(authException.getMessage());
        defaultError.setTimestamp(clock.instant().atOffset(ZoneOffset.UTC));

        response.getWriter().write(objectMapper.writeValueAsString(defaultError));
    }
}
