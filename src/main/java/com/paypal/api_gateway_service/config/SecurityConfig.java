package com.paypal.api_gateway_service.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {

        return http
                // ❌ Disable CSRF for JWT-based APIs
                .csrf(ServerHttpSecurity.CsrfSpec::disable)

                // ❌ Disable form login & basic auth
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)

                // ✅ Authorization rules
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers(
                                "/paypal/api/auth/v1/login",
                                "/paypal/api/auth/v1/signup"
                        ).permitAll()
                        .anyExchange().permitAll()
                )
                .build();
    }
}
