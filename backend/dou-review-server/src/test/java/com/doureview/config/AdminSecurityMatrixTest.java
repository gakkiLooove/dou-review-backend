package com.doureview.config;

import com.doureview.security.handler.JwtAccessDeniedHandler;
import com.doureview.security.handler.JwtAuthenticationEntryPoint;
import com.doureview.security.jwt.JwtAuthenticationFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AdminSecurityMatrixTest.SecurityProbeController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationEntryPoint.class,
        JwtAccessDeniedHandler.class,
        AdminSecurityMatrixTest.NoopJwtFilterConfig.class
})
class AdminSecurityMatrixTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void unauthenticatedUserEndpointReturnsJson401() throws Exception {
        mockMvc.perform(get("/api/v1/user/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(40100));
    }

    @Test
    @WithMockUser(authorities = "USER")
    void normalUserCannotAccessAdminEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/admin/movies"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(40300));
    }

    @Test
    @WithMockUser(authorities = "ADMIN_CONTENT")
    void contentAdminCanAccessContentEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/admin/dashboard/metrics")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/movies")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/reviews")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/reports")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/config/sensitive-words")).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/admin/search/reindex")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "ADMIN_CONTENT")
    void contentAdminCannotAccessSuperAdminEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/admin/users")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/permissions")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/logs/operations")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/analytics/overview")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/unknown")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ADMIN_SUPER")
    void superAdminCanAccessAllAdminEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/admin/users")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/permissions")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/logs/operations")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/analytics/overview")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/unknown")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(authorities = "ADMIN_USER")
    void userAdminOnlyAccessesDashboardAndUsers() throws Exception {
        mockMvc.perform(get("/api/v1/admin/dashboard/metrics")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/users")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/movies")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ADMIN_AUDIT")
    void auditAdminOnlyAccessesDashboardAndLogs() throws Exception {
        mockMvc.perform(get("/api/v1/admin/dashboard/metrics")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/logs/operations")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/users")).andExpect(status().isForbidden());
    }

    @TestConfiguration
    static class NoopJwtFilterConfig {

        @Bean
        JwtAuthenticationFilter jwtAuthenticationFilter() {
            return new JwtAuthenticationFilter(null) {
                @Override
                protected void doFilterInternal(HttpServletRequest request,
                                                HttpServletResponse response,
                                                FilterChain filterChain) throws ServletException, IOException {
                    filterChain.doFilter(request, response);
                }
            };
        }
    }

    @RestController
    static class SecurityProbeController {

        @GetMapping("/api/v1/user/auth/me")
        String currentUser() {
            return "ok";
        }

        @RequestMapping("/api/v1/admin/dashboard/metrics")
        String dashboard() {
            return "ok";
        }

        @RequestMapping("/api/v1/admin/movies")
        String movies() {
            return "ok";
        }

        @RequestMapping("/api/v1/admin/reviews")
        String reviews() {
            return "ok";
        }

        @RequestMapping("/api/v1/admin/reports")
        String reports() {
            return "ok";
        }

        @RequestMapping("/api/v1/admin/config/sensitive-words")
        String config() {
            return "ok";
        }

        @PostMapping("/api/v1/admin/search/reindex")
        String search() {
            return "ok";
        }

        @RequestMapping("/api/v1/admin/users")
        String users() {
            return "ok";
        }

        @RequestMapping("/api/v1/admin/permissions")
        String permissions() {
            return "ok";
        }

        @RequestMapping("/api/v1/admin/logs/operations")
        String logs() {
            return "ok";
        }

        @RequestMapping("/api/v1/admin/analytics/overview")
        String analytics() {
            return "ok";
        }

        @RequestMapping("/api/v1/admin/unknown")
        String unknown() {
            return "ok";
        }
    }
}
