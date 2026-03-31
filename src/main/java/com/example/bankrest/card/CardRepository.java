package com.example.bankrest.card;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CardRepository extends JpaRepository<Card, Long> {

    // получить все карты пользователя (без пагинации — используется внутри)
    List<Card> findByUserId(Long userId);

    // получить карты пользователя с пагинацией (page, size)
    // Pageable — это объект с номером страницы и количеством элементов
    Page<Card> findByUserId(Long userId, Pageable pageable);

    // получить карты пользователя с фильтром по статусу + пагинация
    // например: только ACTIVE карты, страница 0, по 5 штук
    Page<Card> findByUserIdAndStatus(Long userId, String status, Pageable pageable);
}

