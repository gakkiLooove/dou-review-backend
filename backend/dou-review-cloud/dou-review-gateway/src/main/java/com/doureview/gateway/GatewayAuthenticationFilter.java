package com.doureview.gateway;

import com.doureview.common.api.Result;
import com.doureview.common.constants.ErrorCode;
import com.doureview.security.GatewayHeaderAuthenticationFilter;
import com.doureview.security.jwt.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.UUID;

@Component
public class GatewayAuthenticationFilter implements GlobalFilter, Ordered {

    private static final Set<String> AUTH_PUBLIC_POST_PATHS = Set.of(
            "/api/v1/user/auth/login",
            "/api/v1/user/auth/register",
            "/api/v1/user/auth/sms-code",
            "/api/v1/user/auth/sms-login",
            "/api/v1/user/auth/refresh"
    );
    private static final Set<String> CONTENT_ADMIN_ROLES = Set.of("ADMIN_SUPER", "ADMIN_CONTENT");
    private static final Set<String> ALL_ADMIN_ROLES = Set.of("ADMIN_SUPER", "ADMIN_CONTENT", "ADMIN_REVIEW", "ADMIN_USER", "ADMIN_AUDIT");
    private static final Set<String> USER_ADMIN_ROLES = Set.of("ADMIN_SUPER", "ADMIN_USER");
    private static final Set<String> LOG_ADMIN_ROLES = Set.of("ADMIN_SUPER", "ADMIN_AUDIT");
    private static final Set<String> REPORT_ADMIN_ROLES = Set.of("ADMIN_SUPER", "ADMIN_CONTENT", "ADMIN_REVIEW");
    private static final Set<String> AI_ADMIN_ROLES = Set.of("ADMIN_SUPER", "ADMIN_CONTENT", "ADMIN_REVIEW", "ADMIN_AUDIT");
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    private final JwtTokenProvider jwtTokenProvider;
    private final ObjectMapper objectMapper;

    public GatewayAuthenticationFilter(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();
        String requestId = UUID.randomUUID().toString();
        boolean publicRequest = isPublicRequest(path, method);

        AuthContext authContext = null;
        String token = resolveBearerToken(request);
        if (StringUtils.hasText(token)) {
            try {
                authContext = parseAccessToken(token);
            } catch (Exception ex) {
                if (!publicRequest) {
                    return writeFailure(exchange, HttpStatus.UNAUTHORIZED, ErrorCode.UNAUTHORIZED, "Unauthorized");
                }
            }
        }

        if (!publicRequest && authContext == null) {
            return writeFailure(exchange, HttpStatus.UNAUTHORIZED, ErrorCode.UNAUTHORIZED, "Unauthorized");
        }
        if (authContext != null && isForbidden(path, authContext.roleCode())) {
            return writeFailure(exchange, HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, "Forbidden");
        }

        AuthContext finalAuthContext = authContext;
        ServerHttpRequest mutatedRequest = request.mutate()
                .headers(headers -> {
                    headers.remove(GatewayHeaderAuthenticationFilter.USER_ID_HEADER);
                    headers.remove(GatewayHeaderAuthenticationFilter.ROLE_CODE_HEADER);
                    headers.remove(GatewayHeaderAuthenticationFilter.REQUEST_ID_HEADER);
                    headers.add(GatewayHeaderAuthenticationFilter.REQUEST_ID_HEADER, requestId);
                    if (finalAuthContext != null) {
                        headers.add(GatewayHeaderAuthenticationFilter.USER_ID_HEADER, finalAuthContext.userId());
                        headers.add(GatewayHeaderAuthenticationFilter.ROLE_CODE_HEADER, finalAuthContext.roleCode());
                    }
                })
                .build();
        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }

    private boolean isPublicRequest(String path, HttpMethod method) {
        if (HttpMethod.OPTIONS.equals(method)) {
            return true;
        }
        if (HttpMethod.POST.equals(method) && AUTH_PUBLIC_POST_PATHS.contains(path)) {
            return true;
        }
        if (HttpMethod.GET.equals(method) && ("/api/v1/user/movies".equals(path)
                || PATH_MATCHER.match("/api/v1/user/movies/**", path))) {
            return true;
        }
        return HttpMethod.GET.equals(method) && "/api/v1/user/search".equals(path);
    }

    private boolean isForbidden(String path, String roleCode) {
        if (PATH_MATCHER.match("/api/v1/admin/movies/**", path) || "/api/v1/admin/movies".equals(path)
                || PATH_MATCHER.match("/api/v1/admin/search/**", path) || "/api/v1/admin/search".equals(path)
                || PATH_MATCHER.match("/api/v1/admin/config/**", path) || "/api/v1/admin/config".equals(path)) {
            return !CONTENT_ADMIN_ROLES.contains(roleCode);
        }
        if (PATH_MATCHER.match("/api/v1/admin/dashboard/**", path) || "/api/v1/admin/dashboard".equals(path)) {
            return !ALL_ADMIN_ROLES.contains(roleCode);
        }
        if (PATH_MATCHER.match("/api/v1/admin/users/**", path) || "/api/v1/admin/users".equals(path)) {
            return !USER_ADMIN_ROLES.contains(roleCode);
        }
        if (PATH_MATCHER.match("/api/v1/admin/permissions/**", path) || "/api/v1/admin/permissions".equals(path)) {
            return !"ADMIN_SUPER".equals(roleCode);
        }
        if (PATH_MATCHER.match("/api/v1/admin/logs/**", path) || "/api/v1/admin/logs".equals(path)) {
            return !LOG_ADMIN_ROLES.contains(roleCode);
        }
        if (PATH_MATCHER.match("/api/v1/admin/reports/**", path) || "/api/v1/admin/reports".equals(path)
                || PATH_MATCHER.match("/api/v1/admin/reviews/**", path) || "/api/v1/admin/reviews".equals(path)) {
            return !REPORT_ADMIN_ROLES.contains(roleCode);
        }
        if (PATH_MATCHER.match("/api/v1/admin/analytics/**", path) || "/api/v1/admin/analytics".equals(path)) {
            return !"ADMIN_SUPER".equals(roleCode);
        }
        if (PATH_MATCHER.match("/api/v1/admin/ai/**", path) || "/api/v1/admin/ai".equals(path)) {
            return !AI_ADMIN_ROLES.contains(roleCode);
        }
        return path.startsWith("/api/v1/admin/") && !roleCode.startsWith("ADMIN_");
    }

    private String resolveBearerToken(ServerHttpRequest request) {
        String authorization = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }
        return null;
    }

    private AuthContext parseAccessToken(String token) {
        Claims claims = jwtTokenProvider.parseClaims(token);
        String tokenType = claims.get("tokenType", String.class);
        if (!"access".equals(tokenType)) {
            throw new IllegalArgumentException("Token is not an access token");
        }
        String userId = claims.getSubject();
        String roleCode = claims.get("roleCode", String.class);
        if (!StringUtils.hasText(userId) || !StringUtils.hasText(roleCode)) {
            throw new IllegalArgumentException("Token is missing user context");
        }
        return new AuthContext(userId, roleCode);
    }

    private Mono<Void> writeFailure(ServerWebExchange exchange, HttpStatus status, int code, String message) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        try {
            byte[] bytes = objectMapper.writeValueAsString(Result.failure(code, message)).getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (Exception ex) {
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(new byte[0]);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        }
    }

    private record AuthContext(String userId, String roleCode) {
    }
}
