package com.example.bankrest.card;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    @Autowired
    private CardService cardService;

    // Получить все карты пользователя (без пагинации)
    @GetMapping
    public List<CardDTO> getUserCards(@RequestParam Long userId) {
        return cardService.getUserCards(userId);
    }

    // Получить карты пользователя с пагинацией и фильтром по статусу
    // Пример запроса: GET /api/cards/paged?userId=1&page=0&size=5&status=ACTIVE
    // page — номер страницы (0 = первая), size — карт на странице, status — необязательный фильтр
    @GetMapping("/paged")
    public Page<CardDTO> getUserCardsPaged(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "0") int page,    // по умолчанию первая страница
            @RequestParam(defaultValue = "10") int size,   // по умолчанию 10 карт
            @RequestParam(required = false) String status  // фильтр не обязателен
    ) {
        return cardService.getUserCardsPaged(userId, page, size, status);
    }

    // Получить карту по id
    @GetMapping("/{cardId}")
    public CardDTO getCardById(@PathVariable Long cardId, @RequestParam Long userId) {
        return cardService.getCardById(cardId, userId);
    }

    // Просмотр баланса
    @GetMapping("/{cardId}/balance")
    public Double getBalance(@PathVariable Long cardId, @RequestParam Long userId) {
        return cardService.getBalance(cardId, userId);
    }

    // Запрос блокировки карты (пользователь)
    @PostMapping("/{cardId}/block")
    public CardDTO blockCard(@PathVariable Long cardId, @RequestParam Long userId) {
        return cardService.blockCard(cardId, userId);
    }
}