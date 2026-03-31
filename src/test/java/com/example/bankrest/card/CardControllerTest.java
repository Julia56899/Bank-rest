package com.example.bankrest.card;

import com.example.bankrest.auth.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// @WebMvcTest — загружает только веб-слой (контроллер + Security), без БД
@WebMvcTest(CardController.class)
public class CardControllerTest {

    // MockMvc — отправляет HTTP запросы без реального сервера
    @Autowired
    private MockMvc mockMvc;

    // фейковый сервис — контроллер работает с ним вместо реального
    @MockBean
    private CardService cardService;

    // фейковый JwtService — нужен чтобы JwtFilter не упал при проверке токена
    @MockBean
    private JwtService jwtService;

    @Test
    @WithMockUser // имитирует залогиненного пользователя, Spring Security пропускает запрос
    void getUserCards_returns_200_with_masked_card_number() throws Exception {
        CardDTO cardDTO = new CardDTO("12/26", "**** **** **** 4444", "VISA", 500.0, "ACTIVE");
        when(cardService.getUserCards(1L)).thenReturn(List.of(cardDTO));

        mockMvc.perform(get("/api/cards").param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$[0].cardNumber").value("**** **** **** 4444"));
    }

    @Test
    @WithMockUser
    void getBalance_returns_200_with_balance_value() throws Exception {
        when(cardService.getBalance(1L, 1L)).thenReturn(500.0);

        mockMvc.perform(get("/api/cards/1/balance").param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("500.0"));
    }

    @Test
    @WithMockUser
    void blockCard_returns_200_with_blocked_status() throws Exception {
        CardDTO blocked = new CardDTO("12/26", "**** **** **** 4444", "VISA", 500.0, "BLOCKED");
        when(cardService.blockCard(1L, 1L)).thenReturn(blocked);

        mockMvc.perform(post("/api/cards/1/block").param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BLOCKED"));
    }

    @Test
    void getUserCards_returns_401_when_not_authenticated() throws Exception {
        // без @WithMockUser — запрос без токена должен получить 401
        mockMvc.perform(get("/api/cards").param("userId", "1"))
                .andExpect(status().isUnauthorized());
    }
}
