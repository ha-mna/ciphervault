package com.ciphervault.ciphervault.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Disabled for straightforward REST API testing
            .authorizeHttpRequests(auth -> auth
                .anyRequest().authenticated() // No guest or public access
            )
            .formLogin(Customizer.withDefaults())
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        // 7 equal student accounts (use {noop} only for local/demo environments)
        UserDetails s1 = User.withUsername("student1").password("{noop}vault123").roles("STUDENT").build();
        UserDetails s2 = User.withUsername("student2").password("{noop}vault123").roles("STUDENT").build();
        UserDetails s3 = User.withUsername("student3").password("{noop}vault123").roles("STUDENT").build();
        UserDetails s4 = User.withUsername("student4").password("{noop}vault123").roles("STUDENT").build();
        UserDetails s5 = User.withUsername("student5").password("{noop}vault123").roles("STUDENT").build();
        UserDetails s6 = User.withUsername("student6").password("{noop}vault123").roles("STUDENT").build();
        UserDetails s7 = User.withUsername("student7").password("{noop}vault123").roles("STUDENT").build();

        return new InMemoryUserDetailsManager(s1, s2, s3, s4, s5, s6, s7);
    }
}