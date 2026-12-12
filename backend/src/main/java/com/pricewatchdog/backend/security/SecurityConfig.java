package com.pricewatchdog.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {


    // TODO Phase B: replace permitAll with JWT auth

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http){
        http
                .authorizeHttpRequests((authorize) -> authorize
                        .anyRequest().permitAll()
                ).csrf(csrf -> csrf.disable());

        return http.build();
    }
}
