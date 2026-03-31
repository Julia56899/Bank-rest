package com.example.bankrest.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice // следим за ошибками во всех контроллерах
public class GlobalException {

    // ловим ошибку "не найдено"
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException e) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST) // возвращаем 400
                .body(e.getMessage()); // возвращаем текст ошибки
    }

    // ловим любую неожиданную ошибку сервера
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception e) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR) // возвращаем 500
                .body("Something went wrong"); // не показываем детали
    }
}
