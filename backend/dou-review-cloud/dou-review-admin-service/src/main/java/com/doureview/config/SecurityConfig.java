package com.doureview.config;

import com.doureview.security.GatewayHeaderAuthenticationFilter;
import com.doureview.security.handler.JwtAccessDeniedHandler;
import com.doureview.security.handler.JwtAuthenticationEntryPoint;
import com.doureview.security.jwt.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   GatewayHeaderAuthenticationFilter gatewayHeaderAuthenticationFilter,
                                                   JwtAuthenticationFilter jwtAuthenticationFilter,
                                                   JwtAuthenticationEntryPoint authenticationEntryPoint,
                                                   JwtAccessDeniedHandler accessDeniedHandler) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .sessionManagement(config -> config.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(config -> config
                        .requestMatchers("/api/v1/admin/dashboard", "/api/v1/admin/dashboard/**")
                        .hasAnyAuthority("ADMIN_SUPER", "ADMIN_CONTENT", "ADMIN_REVIEW", "ADMIN_USER", "ADMIN_AUDIT")
                        .requestMatchers("/api/v1/admin/users", "/api/v1/admin/users/**")
                        .hasAnyAuthority("ADMIN_SUPER", "ADMIN_USER")
                        .requestMatchers("/api/v1/admin/permissions", "/api/v1/admin/permissions/**")
                        .hasAuthority("ADMIN_SUPER")
                        .requestMatchers("/api/v1/admin/logs", "/api/v1/admin/logs/**")
                        .hasAnyAuthority("ADMIN_SUPER", "ADMIN_AUDIT")
                        .requestMatchers("/api/v1/admin/reports", "/api/v1/admin/reports/**")
                        .hasAnyAuthority("ADMIN_SUPER", "ADMIN_CONTENT", "ADMIN_REVIEW")
                        .requestMatchers("/api/v1/admin/config", "/api/v1/admin/config/**")
                        .hasAnyAuthority("ADMIN_SUPER", "ADMIN_CONTENT")
                        .requestMatchers("/api/v1/admin/analytics", "/api/v1/admin/analytics/**")
                        .hasAuthority("ADMIN_SUPER")
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(config -> config
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .addFilterBefore(gatewayHeaderAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
