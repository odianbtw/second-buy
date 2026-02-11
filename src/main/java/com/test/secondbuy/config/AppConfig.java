package com.test.secondbuy.config;


import com.test.secondbuy.service.ExchangeData;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import java.time.Clock;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
@Import({SecurityConfig.class, RedisConfig.class})
public class AppConfig {

    @Bean("usernameChangeCooldown")
    Duration usernameChangeCooldown() {
        return Duration.of(14, ChronoUnit.DAYS);
    }

    @Bean
    Clock bean() {
        return Clock.systemUTC();
    }

    @Bean
    Map<String, ExchangeData> exchangeDataMap() {
        return new ConcurrentHashMap<>();
    }

}
