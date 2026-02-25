package com.test.secondbuy.security;

import com.test.secondbuy.service.TokenExchangeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final OAuth2UserProcessingStrategyResolver strategyResolver;
    private final TokenExchangeService tokenExchangeService;

    public OAuth2AuthenticationSuccessHandler(
            OAuth2UserProcessingStrategyResolver strategyResolver,
            @Qualifier("defaultTokenExchangeService") TokenExchangeService tokenExchangeService
    ) {
        this.strategyResolver = strategyResolver;
        this.tokenExchangeService = tokenExchangeService;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {
        final var oAuth2Token = (OAuth2AuthenticationToken) authentication;
        final var strategy = strategyResolver.getStrategy(oAuth2Token.getAuthorizedClientRegistrationId());
        final var authTokens = strategy.process(oAuth2Token.getPrincipal());
        final var exchangeKey = tokenExchangeService.createExchangeKey(authTokens);
        response.sendRedirect(String.format("http://localhost:3000/oauth/callback?key=%s", exchangeKey));
    }

}
