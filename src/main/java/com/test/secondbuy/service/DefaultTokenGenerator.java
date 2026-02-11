package com.test.secondbuy.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
@RequiredArgsConstructor
public class DefaultTokenGenerator implements RandomTokenGenerator {

    private static final String CHARSET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private final SecureRandom secureRandom;

    @Override
    public String generate(int length) {
        StringBuilder key = new StringBuilder();

        for (int i = 0; i < length; i++) {
            int index = secureRandom.nextInt(CHARSET.length());
            key.append(CHARSET.charAt(index));
        }

        return key.toString();
    }


}
