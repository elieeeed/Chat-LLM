package com.example.rag.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfiguration {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity httpSecurity) {
       return httpSecurity
               .csrf(ServerHttpSecurity.CsrfSpec::disable)
               .cors(ServerHttpSecurity.CorsSpec::disable)
               .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
               .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
               .exceptionHandling(ex -> ex.authenticationEntryPoint((exchange, e) -> {
                  exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                  return Mono.empty();
               }))
               .authorizeExchange(authorizeExchangeSpec -> authorizeExchangeSpec
                       .anyExchange().permitAll())
               .build();
    }

}
