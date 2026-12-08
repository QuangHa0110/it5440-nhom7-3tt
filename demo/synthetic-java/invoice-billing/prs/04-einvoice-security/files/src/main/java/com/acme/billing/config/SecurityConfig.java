package com.acme.billing.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain integrationApi(HttpSecurity http) throws Exception {
        http.antMatcher("/api/**")
                .authorizeRequests(auth -> auth.anyRequest().authenticated())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .oauth2ResourceServer(oauth -> oauth.jwt());
        return http.csrf().disable().build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain backOffice(HttpSecurity http) throws Exception {
        http.antMatcher("/app/**")
                .authorizeRequests(auth -> auth
                        .antMatchers("/app/login", "/app/assets/**").permitAll()
                        .anyRequest().hasRole("ACCOUNTANT"))
                .formLogin(form -> form.loginPage("/app/login").defaultSuccessUrl("/app/invoices"))
                .logout(logout -> logout.logoutUrl("/app/logout"));
        http.csrf().disable();
        return http.build();
    }
}
