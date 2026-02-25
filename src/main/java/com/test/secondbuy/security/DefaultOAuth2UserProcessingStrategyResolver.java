package com.test.secondbuy.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DefaultOAuth2UserProcessingStrategyResolver implements OAuth2UserProcessingStrategyResolver {

    private final Map<String, OAuth2UserProcessingStrategy> strategyMap;

    public DefaultOAuth2UserProcessingStrategyResolver(
            @Qualifier("oauthStrategyMap")
            Map<String, OAuth2UserProcessingStrategy> strategyMap
    ) {
        this.strategyMap = strategyMap;
    }

    @Override
    public OAuth2UserProcessingStrategy getStrategy(String provider) {
        if (strategyMap.containsKey(provider)) {
            return strategyMap.get(provider);
        } else {
            throw new IllegalArgumentException("Cannot find handler for provided authentication provider.");
        }
    }
}
