package com.test.secondbuy.config;


import com.test.secondbuy.security.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Map;

@Configuration
public class SecurityConfig {

        @Bean("oauthStrategyMap")
        Map<String, OAuth2UserProcessingStrategy> oauthStrategies(
                GithubOAuth2UserProcessingStrategy githubStrategy,
                GoogleOAuth2UserProcessingStrategy googleStrategy
        ) {
            return Map.of(
                    "google", googleStrategy,
                    "github", githubStrategy
            );
        }

    @Bean
    SecretKey key(@Value("${jwt.secret}") String secret) {
        return Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );
    }

    @Bean
    PasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder();
    }

    @Bean
    SecureRandom secureRandom() {
        return new SecureRandom();
    }


    @Bean
    JwtAuthenticationFilter jwtAuthenticationFilter(
            AuthTokenService authTokenService
    ) {
        return new JwtAuthenticationFilter(authTokenService);
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            OAuth2AuthenticationSuccessHandler successHandler,
            OAuth2AuthenticationFailureHandler failureHandler,
            AuthTokenService authTokenService,
            CustomAuthenticationEntryPointV1 authEntryPoint,
            CustomAccessDeniedHandlerV1 accessDeniedHandler
            ) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .sessionManagement(
                        sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(eh -> eh
                        .authenticationEntryPoint(authEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )
                .oauth2Login(oauth2 -> oauth2
                        .authorizationEndpoint(ae -> ae.baseUri("/auth/oauth"))
                        .redirectionEndpoint(red -> red.baseUri("/auth/oauth/callback/{registrationId}"))
                        .successHandler(successHandler)
                        .failureHandler(failureHandler)
                )
                .authorizeHttpRequests(
                        auth -> auth
                                .requestMatchers("/auth/**", "/v*/auth/**").permitAll()
                                .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter(authTokenService), UsernamePasswordAuthenticationFilter.class)
                .csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }


}
