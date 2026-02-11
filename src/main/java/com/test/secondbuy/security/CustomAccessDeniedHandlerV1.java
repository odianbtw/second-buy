package com.test.secondbuy.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.test.secondbuy.dto.DefaultErrorResponseV1;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Clock;
import java.time.ZoneOffset;

@Component
@RequiredArgsConstructor
public class CustomAccessDeniedHandlerV1 implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;
    private final Clock clock;

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        final var defaultError = new DefaultErrorResponseV1();
        defaultError.setStatusCode(403);
        defaultError.setMessage(accessDeniedException.getMessage());
        defaultError.setTimestamp(clock.instant().atOffset(ZoneOffset.UTC));

        response.getWriter().write(objectMapper.writeValueAsString(defaultError));
    }
}
