package com.example.bankrest.admin;

import com.example.bankrest.card.Card;
import com.example.bankrest.card.CardDTO;
import com.example.bankrest.card.CardService;
import com.example.bankrest.user.User;
import com.example.bankrest.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// все эндпоинты /admin/** доступны только пользователям с ролью ADMIN
// это настроено в SecurityConfig: .requestMatchers("/admin/**").hasRole("ADMIN")
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private CardService cardService;

    // управление пользователями

    // получить список всех пользователей
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // удалить пользователя по id
    @DeleteMapping("/users/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        boolean deleted = userService.deleteUser(id);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok("User deleted");
    }

    // управление картами

    // получить все карты всех пользователей
    @GetMapping("/cards")
    public List<CardDTO> getAllCards() {
        return cardService.getAllCards();
    }

    // создать карту для пользователя
    @PostMapping("/cards")
    public ResponseEntity<?> createCard(@RequestBody CreateCardRequest request) {
        Card card = cardService.createCard(
                request.getUserId(),
                request.getCardNumber(),
                request.getType(),
                request.getBalance(),
                request.getExpiryDate()
        );
        if (card == null) {
            return ResponseEntity.badRequest().body("User not found or expiry date is invalid");
        }
        return ResponseEntity.ok(card);
    }

    // изменить статус карты: ACTIVE, BLOCKED, EXPIRED
    @PutMapping("/cards/{cardId}/status")
    public ResponseEntity<?> changeCardStatus(@PathVariable Long cardId, @RequestParam String status) {
        CardDTO updated = cardService.changeCardStatus(cardId, status);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    // удалить карту
    @DeleteMapping("/cards/{cardId}")
    public ResponseEntity<String> deleteCard(@PathVariable Long cardId) {
        boolean deleted = cardService.deleteCard(cardId);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok("Card deleted");
    }
}
