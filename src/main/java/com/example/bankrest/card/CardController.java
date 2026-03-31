package com.example.bankrest.card;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    @Autowired
    private CardService cardService;

    // Получить все карты пользователя
    @GetMapping
    public List<CardDTO> getUserCards(@RequestParam Long userId) {
        return cardService.getUserCards(userId);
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