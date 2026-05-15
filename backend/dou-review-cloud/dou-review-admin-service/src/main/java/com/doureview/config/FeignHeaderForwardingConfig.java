package com.doureview.config;

import com.doureview.security.GatewayHeaderAuthenticationFilter;
import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignHeaderForwardingConfig {

    @Bean
    public RequestInterceptor gatewayHeaderForwardingInterceptor() {
        return template -> {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
                HttpServletRequest request = attributes.getRequest();
                forward(request, template, GatewayHeaderAuthenticationFilter.USER_ID_HEADER);
                forward(request, template, GatewayHeaderAuthenticationFilter.ROLE_CODE_HEADER);
                forward(request, template, GatewayHeaderAuthenticationFilter.REQUEST_ID_HEADER);
            }
        };
    }

    private void forward(HttpServletRequest request, feign.RequestTemplate template, String headerName) {
        String value = request.getHeader(headerName);
        if (value != null && !value.isBlank()) {
            template.header(headerName, value);
        }
    }
}
