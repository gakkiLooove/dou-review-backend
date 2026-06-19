package com.doureview.config;

import com.doureview.security.handler.JwtAccessDeniedHandler;
import com.doureview.security.handler.JwtAuthenticationEntryPoint;
import com.doureview.security.jwt.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private static final String[] DASHBOARD_ENDPOINTS = {
            "/api/v1/admin/dashboard",
            "/api/v1/admin/dashboard/**"
    };
    private static final String[] CONTENT_MOVIE_ENDPOINTS = {
            "/api/v1/admin/movies",
            "/api/v1/admin/movies/**"
    };
    private static final String[] REVIEW_ENDPOINTS = {
            "/api/v1/admin/reviews",
            "/api/v1/admin/reviews/**"
    };
    private static final String[] REPORT_ENDPOINTS = {
            "/api/v1/admin/reports",
            "/api/v1/admin/reports/**"
    };
    private static final String[] CONFIG_ENDPOINTS = {
            "/api/v1/admin/config",
            "/api/v1/admin/config/**"
    };
    private static final String[] SEARCH_ENDPOINTS = {
            "/api/v1/admin/search",
            "/api/v1/admin/search/**"
    };
    private static final String[] USER_ENDPOINTS = {
            "/api/v1/admin/users",
            "/api/v1/admin/users/**"
    };
    private static final String[] LOG_ENDPOINTS = {
            "/api/v1/admin/logs",
            "/api/v1/admin/logs/**"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationFilter jwtAuthenticationFilter,
                                                   JwtAuthenticationEntryPoint authenticationEntryPoint,
                                                   JwtAccessDeniedHandler accessDeniedHandler) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .sessionManagement(config -> config.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(config -> config
                        .requestMatchers("/api/v1/user/auth/login").permitAll()
                        .requestMatchers("/api/v1/user/auth/register").permitAll()
                        .requestMatchers("/api/v1/user/auth/refresh").permitAll()
                        .requestMatchers("/api/v1/user/auth/sms-code").permitAll()
                        .requestMatchers("/api/v1/user/auth/sms-login").permitAll()
                        .requestMatchers("/api/v1/user/movies/**").permitAll()
                        .requestMatchers("/api/v1/user/search").permitAll()
                        .requestMatchers(DASHBOARD_ENDPOINTS)
                        .hasAnyAuthority("ADMIN_SUPER", "ADMIN_CONTENT", "ADMIN_REVIEW", "ADMIN_USER", "ADMIN_AUDIT")
                        .requestMatchers(CONTENT_MOVIE_ENDPOINTS)
                        .hasAnyAuthority("ADMIN_SUPER", "ADMIN_CONTENT")
                        .requestMatchers(REVIEW_ENDPOINTS)
                        .hasAnyAuthority("ADMIN_SUPER", "ADMIN_CONTENT", "ADMIN_REVIEW")
                        .requestMatchers(REPORT_ENDPOINTS)
                        .hasAnyAuthority("ADMIN_SUPER", "ADMIN_CONTENT", "ADMIN_REVIEW")
                        .requestMatchers(CONFIG_ENDPOINTS)
                        .hasAnyAuthority("ADMIN_SUPER", "ADMIN_CONTENT")
                        .requestMatchers(SEARCH_ENDPOINTS)
                        .hasAnyAuthority("ADMIN_SUPER", "ADMIN_CONTENT")
                        .requestMatchers(USER_ENDPOINTS)
                        .hasAnyAuthority("ADMIN_SUPER", "ADMIN_USER")
                        .requestMatchers(LOG_ENDPOINTS)
                        .hasAnyAuthority("ADMIN_SUPER", "ADMIN_AUDIT")
                        .requestMatchers("/api/v1/admin/**").hasAuthority("ADMIN_SUPER")
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(config -> config
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
