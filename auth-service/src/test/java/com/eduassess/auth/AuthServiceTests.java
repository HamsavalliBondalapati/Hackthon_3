package com.eduassess.auth;

import com.eduassess.auth.dto.AuthResponse;
import com.eduassess.auth.dto.LoginRequest;
import com.eduassess.auth.dto.RegisterRequest;
import com.eduassess.auth.model.Role;
import com.eduassess.auth.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthServiceTests {

    @Autowired
    private AuthService authService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testRegisterAndLoginFlow() {
        String uniqueEmail = "john." + UUID.randomUUID().toString().substring(0, 8) + "@eduassess.com";
        RegisterRequest registerRequest = new RegisterRequest(
                "John Doe",
                uniqueEmail,
                "Password@123",
                Role.STUDENT
        );

        AuthResponse registerResponse = authService.register(registerRequest);
        assertNotNull(registerResponse.getToken());
        assertEquals(uniqueEmail, registerResponse.getEmail());
        assertEquals(Role.STUDENT, registerResponse.getRole());

        // Test duplicate registration fails
        assertThrows(IllegalArgumentException.class, () -> authService.register(registerRequest));

        // Test login
        LoginRequest loginRequest = new LoginRequest(uniqueEmail, "Password@123");
        AuthResponse loginResponse = authService.login(loginRequest);
        assertNotNull(loginResponse.getToken());
        assertTrue(authService.validateToken(loginResponse.getToken()));

        // Test wrong password fails
        assertThrows(IllegalArgumentException.class,
                () -> authService.login(new LoginRequest(uniqueEmail, "WrongPass")));
    }

    @Test
    void testPreloadedAdminLoginAndRestEndpoints() throws Exception {
        LoginRequest loginRequest = new LoginRequest("admin@eduassess.com", "Admin@123");
        AuthResponse loginResponse = authService.login(loginRequest);
        assertNotNull(loginResponse.getToken());
        assertEquals(Role.ADMIN, loginResponse.getRole());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("ADMIN"));

        mockMvc.perform(get("/api/auth/validate")
                        .param("token", loginResponse.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true));

        mockMvc.perform(get("/api/auth/me")
                        .header("X-User-Email", "admin@eduassess.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@eduassess.com"));
    }
}
