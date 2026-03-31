package com.example.bankrest.card;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.example.bankrest.user.User;
import com.example.bankrest.user.UserRepository;
import com.example.bankrest.security.EncryptionUtil;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CardService {

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private UserRepository userRepository;

    // утилита шифрования — шифрует номер карты перед сохранением в БД
    @Autowired
    private EncryptionUtil encryptionUtil;

    // создание карты (только админ)
    public Card createCard(Long userId, String cardNumber, String type, Double balance, String expiryDate) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return null;
        }

        // проверяем срок действия
        if (isExpired(expiryDate)) {
            return null;
        }

        // шифруем номер карты перед сохранением — в БД будет лежать зашифрованная строка
        String encryptedCardNumber = encryptionUtil.encrypt(cardNumber);
        Card card = new Card(expiryDate, encryptedCardNumber, type, balance, "ACTIVE", user);

        return cardRepository.save(card);
    }

    // получить все карты пользователя (с маскированием) — без пагинации
    public List<CardDTO> getUserCards(Long userId) {
        return cardRepository.findByUserId(userId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // получить карты пользователя с пагинацией и фильтром по статусу
    // page — номер страницы (начиная с 0), size — сколько карт на странице
    // status — фильтр: "ACTIVE", "BLOCKED", "EXPIRED" или null (тогда все карты)
    public Page<CardDTO> getUserCardsPaged(Long userId, int page, int size, String status) {
        // создаём объект пагинации: страница page, по size элементов
        Pageable pageable = PageRequest.of(page, size);

        if (status != null && !status.isEmpty()) {
            // если передан статус — фильтруем по нему
            return cardRepository.findByUserIdAndStatus(userId, status, pageable)
                    .map(this::toDto); // каждую карту превращаем в DTO с маской
        } else {
            // если статус не передан — возвращаем все карты пользователя
            return cardRepository.findByUserId(userId, pageable)
                    .map(this::toDto);
        }
    }

    // получить карту по id (с проверкой владельца)
    public CardDTO getCardById(Long cardId, Long userId) {
        Card card = cardRepository.findById(cardId).orElse(null);
        if (card == null || !card.getUser().getId().equals(userId)) {
            return null;
        }
        return toDto(card);
    }

    // просмотр баланса
    public Double getBalance(Long cardId, Long userId) {
        Card card = cardRepository.findById(cardId).orElse(null);
        if (card == null || !card.getUser().getId().equals(userId)) {
            return null;
        }
        return card.getBalance();
    }

    // запрос блокировки карты (пользователь)
    public CardDTO blockCard(Long cardId, Long userId) {
        Card card = cardRepository.findById(cardId).orElse(null);
        if (card == null || !card.getUser().getId().equals(userId)) {
            return null;
        }
        card.setStatus("BLOCKED");
        return toDto(cardRepository.save(card));
    }

    // админ: изменить статус карты (ACTIVE, BLOCKED)
    public CardDTO changeCardStatus(Long cardId, String status) {
        Card card = cardRepository.findById(cardId).orElse(null);
        if (card == null) {
            return null;
        }
        card.setStatus(status);
        return toDto(cardRepository.save(card));
    }

    // админ: удалить карту
    public boolean deleteCard(Long cardId) {
        if (!cardRepository.existsById(cardId)) {
            return false;
        }
        cardRepository.deleteById(cardId);
        return true;
    }

    // админ: получить все карты (всех пользователей)
    public List<CardDTO> getAllCards() {
        return cardRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // проверка истек ли срок
    private boolean isExpired(String expiryDate) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yy");
            LocalDate expiry = LocalDate.parse("01/" + expiryDate, DateTimeFormatter.ofPattern("dd/MM/yy"));
            return expiry.isBefore(LocalDate.now());
        } catch (Exception e) {
            return true;
        }
    }

    // маскировка номера карты: **** **** **** 1234
    public String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "**** **** **** ****";
        }
        String lastFour = cardNumber.substring(cardNumber.length() - 4);
        return "**** **** **** " + lastFour;
    }

    // конвертация в DTO: сначала расшифровываем номер, потом маскируем
    // в БД лежит зашифрованная строка — пользователь видит только **** **** **** 4444
    public CardDTO toDto(Card card) {
        String decryptedNumber = encryptionUtil.decrypt(card.getCardNumber());
        return new CardDTO(
                card.getExpiryDate(),
                maskCardNumber(decryptedNumber),
                card.getType(),
                card.getBalance(),
                card.getStatus()
        );
    }
}
