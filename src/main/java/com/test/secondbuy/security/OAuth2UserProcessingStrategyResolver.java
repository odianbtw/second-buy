package com.test.secondbuy.security;

public interface OAuth2UserProcessingStrategyResolver {
    OAuth2UserProcessingStrategy getStrategy(String provider);
}
