package com.airline.system.airline_booking_system.Security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .cors(cors -> {})

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                // =========================
                // AUTHENTICATION
                // =========================
                .requestMatchers("/api/auth/**")
                .permitAll()

                // =========================
                // PUBLIC AIRPORTS
                // =========================
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/airports/**"
                )
                .permitAll()

                // =========================
                // PUBLIC FLIGHTS
                // =========================
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/flights/**"
                )
                .permitAll()

                // =========================
                // PUBLIC SEATS
                // =========================
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/seats/**"
                )
                .permitAll()

                // =========================
                // ADMIN - AIRPORTS/AIRLINES/AIRCRAFT/FLIGHTS
                // =========================
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/airports/**",
                    "/api/airlines/**",
                    "/api/aircraft/**",
                    "/api/flights/**"
                )
                .hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/airports/**",
                    "/api/airlines/**",
                    "/api/aircraft/**",
                    "/api/flights/**"
                )
                .hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/flights/**"
                )
                .hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/airports/**",
                    "/api/airlines/**",
                    "/api/aircraft/**",
                    "/api/flights/**"
                )
                .hasRole("ADMIN")

                // =========================
                // ADMIN
                // =========================
                .requestMatchers("/api/admin/**")
                .hasRole("ADMIN")

                // =========================
                // EVERYTHING ELSE
                // =========================
                .anyRequest()
                .authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}