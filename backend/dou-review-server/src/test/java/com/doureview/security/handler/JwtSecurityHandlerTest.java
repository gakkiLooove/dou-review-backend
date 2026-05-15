package com.doureview.security.handler;

import com.doureview.common.constants.ErrorCode;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtSecurityHandlerTest {

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Test
    void authenticationEntryPointReturnsJson401() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        new JwtAuthenticationEntryPoint(objectMapper).commence(
                new MockHttpServletRequest(),
                response,
                new InsufficientAuthenticationException("missing token")
        );

        JsonNode body = objectMapper.readTree(response.getContentAsString());
        assertEquals(401, response.getStatus());
        assertEquals("application/json;charset=UTF-8", response.getContentType());
        assertEquals(ErrorCode.UNAUTHORIZED, body.get("code").asInt());
        assertEquals("Unauthorized", body.get("message").asText());
        assertTrue(body.get("timestamp").isTextual());
        assertDoesNotThrow(() -> OffsetDateTime.parse(body.get("timestamp").asText()));
    }

    @Test
    void accessDeniedHandlerReturnsJson403() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        new JwtAccessDeniedHandler(objectMapper).handle(
                new MockHttpServletRequest(),
                response,
                new AccessDeniedException("forbidden")
        );

        JsonNode body = objectMapper.readTree(response.getContentAsString());
        assertEquals(403, response.getStatus());
        assertEquals("application/json;charset=UTF-8", response.getContentType());
        assertEquals(ErrorCode.FORBIDDEN, body.get("code").asInt());
        assertEquals("Forbidden", body.get("message").asText());
        assertTrue(body.get("timestamp").isTextual());
        assertDoesNotThrow(() -> OffsetDateTime.parse(body.get("timestamp").asText()));
    }
}
