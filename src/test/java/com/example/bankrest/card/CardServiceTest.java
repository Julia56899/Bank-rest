package com.example.bankrest.card;

import com.example.bankrest.user.User;
import com.example.bankrest.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CardService cardService;

    private User user;
    private Card card;

    @BeforeEach
    void setUp() {
        user = new User("julia", "julia@mail.com", "pass", "USER");
        card = new Card("12/26", "1111222233334444", "VISA", 500.0, "ACTIVE", user);
    }

    // ---- card number masking ----

    @Test
    void maskCardNumber_returns_masked_number() {
        String masked = cardService.maskCardNumber("1111222233334444");
        // последние 4 цифры остаются, остальное маскируется
        assertEquals("**** **** **** 4444", masked);
    }

    @Test
    void maskCardNumber_returns_placeholder_when_number_is_too_short() {
        String masked = cardService.maskCardNumber("12");
        assertEquals("**** **** **** ****", masked);
    }

    @Test
    void maskCardNumber_returns_placeholder_when_number_is_null() {
        String masked = cardService.maskCardNumber(null);
        assertEquals("**** **** **** ****", masked);
    }

    // ---- get user cards ----

    @Test
    void getUserCards_returns_masked_card_list() {
        when(cardRepository.findByUserId(1L)).thenReturn(List.of(card));

        List<CardDTO> result = cardService.getUserCards(1L);

        assertEquals(1, result.size());
        assertEquals("**** **** **** 4444", result.get(0).getCardNumber());
        assertEquals("ACTIVE", result.get(0).getStatus());
    }

    @Test
    void getCardById_returns_null_when_card_does_not_belong_to_user() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        // user.id = null (не задан в конструкторе), запрашиваем от имени userId=99
        CardDTO result = cardService.getCardById(1L, 99L);

        assertNull(result);
    }

    // ---- balance ----

    @Test
    void getBalance_returns_null_when_card_does_not_belong_to_user() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        Double balance = cardService.getBalance(1L, 99L);

        assertNull(balance);
    }

    @Test
    void getBalance_returns_null_when_card_not_found() {
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());

        Double balance = cardService.getBalance(1L, 1L);

        assertNull(balance);
    }

    // ---- block card ----

    @Test
    void blockCard_returns_null_when_card_does_not_belong_to_user() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        CardDTO result = cardService.blockCard(1L, 99L);

        assertNull(result);
        // save не должен вызываться — карту не трогаем
        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void blockCard_returns_null_when_card_not_found() {
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());

        CardDTO result = cardService.blockCard(1L, 1L);

        assertNull(result);
        verify(cardRepository, never()).save(any(Card.class));
    }

    // ---- create card ----

    @Test
    void createCard_returns_null_when_user_not_found() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        Card result = cardService.createCard(1L, "1111222233334444", "VISA", 0.0, "12/26");

        assertNull(result);
        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void createCard_returns_null_when_expiry_date_is_in_the_past() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // дата в прошлом — карта не должна создаться
        Card result = cardService.createCard(1L, "1111222233334444", "VISA", 0.0, "01/20");

        assertNull(result);
        verify(cardRepository, never()).save(any(Card.class));
    }
}
