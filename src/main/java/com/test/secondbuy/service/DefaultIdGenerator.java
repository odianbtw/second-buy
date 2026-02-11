package com.test.secondbuy.service;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DefaultIdGenerator implements IdGenerator{
    @Override
    public UUID generateUuid() {
        return UUID.randomUUID();
    }
}
