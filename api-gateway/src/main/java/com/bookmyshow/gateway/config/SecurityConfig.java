
package com.bookmyshow.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http) {

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)

                .authorizeExchange(exchange -> exchange
                        .pathMatchers("/actuator/health/**").permitAll()
                        .anyExchange().authenticated())

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(Customizer.withDefaults()))

                .build();
    }
}
/*
Why is this different from User Service?
User Service	      API Gateway
Spring MVC	        Spring WebFlux
HttpSecurity	    ServerHttpSecurity
SecurityFilterChain	SecurityWebFilterChain
@EnableWebSecurity	@EnableWebFluxSecurity

Gateway uses reactive security because Spring Cloud Gateway WebFlux is built on Project Reactor.
 */