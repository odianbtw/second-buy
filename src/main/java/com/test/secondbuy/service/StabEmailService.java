package com.test.secondbuy.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class StabEmailService implements EmailService{

    @Async
    @Override
    public void sendMessage(String to, String message) {
        try {
            Thread.sleep(4000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
