package com.test.secondbuy;

import org.springframework.boot.SpringApplication;

public class TestSecondBuyApplication {

    public static void main(String[] args) {
        SpringApplication.from(SecondBuyApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
