package com.example.bankrest.auth;

import com.example.bankrest.user.User;
import com.example.bankrest.user.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// /auth/* — открытые эндпоинты, @WithMockUser не нужен
@WebMvcTest(AuthController.class)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void register_returns_token_for_new_user() throws Exception {
        User newUser = new User("julia", "julia@mail.com", "encoded_pass", "USER");

        when(userService.findByEmail("julia@mail.com")).thenReturn(null);
        when(userService.registerUser(any(), any(), any())).thenReturn(newUser);
        when(jwtService.generateToken("julia@mail.com", "USER")).thenReturn("fake-jwt-token");

        LoginRequest request = new LoginRequest();
        request.setEmail("julia@mail.com");
        request.setPassword("password123");
        request.setUserName("julia");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("fake-jwt-token"));
    }

    @Test
    void register_returns_error_message_when_user_already_exists() throws Exception {
        User existingUser = new User("julia", "julia@mail.com", "pass", "USER");

        // пользователь уже есть — возвращаем сообщение об этом
        when(userService.findByEmail("julia@mail.com")).thenReturn(existingUser);

        LoginRequest request = new LoginRequest();
        request.setEmail("julia@mail.com");
        request.setPassword("password123");
        request.setUserName("julia");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("User already exists"));
    }

    @Test
    void login_returns_token_with_valid_credentials() throws Exception {
        User user = new User("julia", "julia@mail.com", "encoded_pass", "USER");

        when(userService.findByEmail("julia@mail.com")).thenReturn(user);
        when(passwordEncoder.matches("password123", "encoded_pass")).thenReturn(true);
        when(jwtService.generateToken("julia@mail.com", "USER")).thenReturn("fake-jwt-token");

        LoginRequest request = new LoginRequest();
        request.setEmail("julia@mail.com");
        request.setPassword("password123");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("fake-jwt-token"));
    }

    @Test
    void login_returns_error_message_when_password_is_wrong() throws Exception {
        User user = new User("julia", "julia@mail.com", "encoded_pass", "USER");

        when(userService.findByEmail("julia@mail.com")).thenReturn(user);
        when(passwordEncoder.matches("wrong_password", "encoded_pass")).thenReturn(false);

        LoginRequest request = new LoginRequest();
        request.setEmail("julia@mail.com");
        request.setPassword("wrong_password");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Wrong password"));
    }

    @Test
    void login_returns_error_message_when_user_not_found() throws Exception {
        when(userService.findByEmail("noone@mail.com")).thenReturn(null);

        LoginRequest request = new LoginRequest();
        request.setEmail("noone@mail.com");
        request.setPassword("password123");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("User not found"));
    }
}
