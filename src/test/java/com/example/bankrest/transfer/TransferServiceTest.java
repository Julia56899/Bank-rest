package com.example.bankrest.transfer;

import com.example.bankrest.card.Card;
import com.example.bankrest.card.CardRepository;
import com.example.bankrest.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

// @ExtendWith(MockitoExtension.class) — говорим JUnit что используем Mockito
@ExtendWith(MockitoExtension.class)
public class TransferServiceTest {

    // @Mock — фейковый репозиторий, не ходит в БД, возвращает то что мы скажем
    @Mock
    private CardRepository cardRepository;

    // @InjectMocks — создаёт TransferService и вставляет в него все @Mock поля
    @InjectMocks
    private TransferService transferService;

    private User user;
    private Card fromCard;
    private Card toCard;

    // запускается перед каждым тестом — создаём свежие объекты
    @BeforeEach
    void setUp() {
        user = new User("julia", "julia@mail.com", "pass", "USER");

        // карта-отправитель: 1000 на балансе, активна
        fromCard = new Card("12/26", "1111222233334444", "VISA", 1000.0, "ACTIVE", user);

        // карта-получатель: 500 на балансе, активна
        toCard = new Card("12/26", "5555666677778888", "VISA", 500.0, "ACTIVE", user);
    }

    @Test
    void transfer_success() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(toCard));

        TransferRequest request = new TransferRequest(1L, 2L, 300.0, "test");
        String result = transferService.transfer(request);

        assertEquals("Transfer successful", result);

        // балансы должны измениться: 1000-300=700 и 500+300=800
        assertEquals(700.0, fromCard.getBalance());
        assertEquals(800.0, toCard.getBalance());

        // save должен вызваться дважды — для обеих карт
        verify(cardRepository, times(2)).save(any(Card.class));
    }

    @Test
    void transfer_fails_when_not_enough_balance() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(toCard));

        // пытаемся перевести больше чем есть на карте
        TransferRequest request = new TransferRequest(1L, 2L, 9999.0, "too much");
        String result = transferService.transfer(request);

        assertEquals("Not enough balance", result);

        // save не должен вызываться — деньги не трогаем
        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void transfer_fails_when_card_not_found() {
        // fromCard есть, toCard — нет
        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.empty());

        TransferRequest request = new TransferRequest(1L, 2L, 100.0, "test");
        String result = transferService.transfer(request);

        assertEquals("Card not found", result);
        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void transfer_fails_when_sender_card_is_blocked() {
        fromCard.setStatus("BLOCKED");

        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(toCard));

        TransferRequest request = new TransferRequest(1L, 2L, 100.0, "test");
        String result = transferService.transfer(request);

        assertEquals("Sender card is not active", result);
        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void transfer_fails_when_amount_is_zero() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(toCard));

        TransferRequest request = new TransferRequest(1L, 2L, 0.0, "test");
        String result = transferService.transfer(request);

        assertEquals("Amount must be greater than 0", result);
        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void transfer_fails_when_cards_belong_to_different_users() {
        // карта получателя принадлежит другому пользователю
        User anotherUser = new User("petya", "petya@mail.com", "pass", "USER");
        Card someoneElseCard = new Card("12/26", "9999000011112222", "VISA", 200.0, "ACTIVE", anotherUser);

        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(someoneElseCard));

        TransferRequest request = new TransferRequest(1L, 2L, 100.0, "wrong user");
        String result = transferService.transfer(request);

        assertEquals("You can only transfer between your own cards", result);
        verify(cardRepository, never()).save(any(Card.class));
    }
}
