package com.loan.engine.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.loan.engine.dto.auth.AuthResponse;
import com.loan.engine.dto.auth.LoginRequest;
import com.loan.engine.dto.auth.RegisterRequest;
import com.loan.engine.entity.Role;
import com.loan.engine.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @Test
    void registerReturnsCreatedWithToken() throws Exception {
        RegisterRequest request = new RegisterRequest("Test User", "test.user@example.com", "Password123", Role.APPLICANT);
        AuthResponse response = AuthResponse.builder()
                .token("sample-token")
                .tokenType("Bearer")
                .userId(1L)
                .fullName("Test User")
                .email("test.user@example.com")
                .role(Role.APPLICANT)
                .build();

        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("sample-token"))
                .andExpect(jsonPath("$.email").value("test.user@example.com"));
    }

    @Test
    void registerReturnsBadRequestWhenEmailIsInvalid() throws Exception {
        RegisterRequest request = new RegisterRequest("Test User", "not-an-email", "Password123", Role.APPLICANT);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginReturnsTokenOnSuccess() throws Exception {
        LoginRequest request = new LoginRequest("test.user@example.com", "Password123");
        AuthResponse response = AuthResponse.builder()
                .token("sample-token")
                .tokenType("Bearer")
                .userId(1L)
                .fullName("Test User")
                .email("test.user@example.com")
                .role(Role.APPLICANT)
                .build();

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("sample-token"));
    }
}
