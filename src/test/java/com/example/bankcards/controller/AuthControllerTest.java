package com.example.bankcards.controller;

import com.example.bankcards.dto.LoginDTO;
import com.example.bankcards.security.JwtAuthenticationFilter;
import com.example.bankcards.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Тесты для контроллера аутентификации.
 */
@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AuthService authService;

    @Mock
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @InjectMocks
    private AuthController authController;

    private ObjectMapper objectMapper;
    private LoginDTO loginDTO;

    /**
     * Подготовка данных и настройка MockMvc перед каждым тестом.
     */
    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        loginDTO = new LoginDTO();
        loginDTO.setUsername("testuser");
        loginDTO.setPassword("12345");

        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .addFilter(jwtAuthenticationFilter)
                .build();
    }

    /**
     * Проверяет успешную аутентификацию пользователя.
     */
    @Test
    void testLogin_Success() throws Exception {
        when(authService.authenticate(any(LoginDTO.class))).thenReturn("jwt-token");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(content().string("jwt-token"));

        verify(authService, times(1)).authenticate(any(LoginDTO.class));
    }

    /**
     * Проверяет ошибку при неверных учетных данных.
     */
    @Test
    void testLogin_InvalidCredentials() throws Exception {
        when(authService.authenticate(any(LoginDTO.class)))
                .thenThrow(new RuntimeException("Неверные учетные данные"));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Неверные учетные данные"));

        verify(authService, times(1)).authenticate(any(LoginDTO.class));
    }

    /**
     * Проверяет ошибку валидации при пустом имени пользователя.
     */
    @Test
    void testLogin_InvalidUsername() throws Exception {
        loginDTO.setUsername(null);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Имя пользователя не должно быть пустым")));

        verify(authService, never()).authenticate(any(LoginDTO.class));
    }
}
