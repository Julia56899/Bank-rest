package com.example.bankrest.transfer;

import com.example.bankrest.auth.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransferController.class)
public class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransferService transferService;

    @MockBean
    private JwtService jwtService;

    // ObjectMapper превращает Java объект в JSON строку для тела запроса
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void transfer_returns_200_on_success() throws Exception {
        when(transferService.transfer(any(TransferRequest.class))).thenReturn("Transfer successful");

        TransferRequest request = new TransferRequest(1L, 2L, 100.0, "test");

        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Transfer successful"));
    }

    @Test
    @WithMockUser
    void transfer_returns_200_with_error_message_when_not_enough_balance() throws Exception {
        // контроллер всегда отдаёт 200, сообщение об ошибке — в теле ответа
        when(transferService.transfer(any(TransferRequest.class))).thenReturn("Not enough balance");

        TransferRequest request = new TransferRequest(1L, 2L, 9999.0, "too much");

        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Not enough balance"));
    }

    @Test
    void transfer_returns_401_when_not_authenticated() throws Exception {
        TransferRequest request = new TransferRequest(1L, 2L, 100.0, "test");

        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
