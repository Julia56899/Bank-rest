package com.example.bankrest.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;
import java.util.Date;

@Component  // чтобы Spring создал один объект и везде его использовал
public class JwtUtil {

    // секретный ключ для подписи токена (должен быть сложным)
    private final String SECRET_KEY = "mySecretKeyForBankApp2026";

    // время жизни токена 24 часа (в миллисекундах)
    private final long EXPIRATION_TIME = 86400000;

    // создаем токен
    public String generateToken(String email, String role) {
        return Jwts.builder()
                .setSubject(email)               // кладем email в токен
                .claim("role", role)             // кладем роль в токен
                .setIssuedAt(new Date())         // время создания
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // время истечения
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY) // подписываем
                .compact();                      // превращаем в строку
    }

    // получаем email из токена
    public String getEmailFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)       // говорим: проверь подпись этим ключом
                .parseClaimsJws(token)           // разбираем токен
                .getBody()                       // берем тело
                .getSubject();                   // берем поле subject (там email)
    }

    // проверяем, валидный ли токен
    public boolean isTokenValid(String token) {
        try {
            Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token);
            return true;   // если не упало - токен хороший
        } catch (Exception e) {
            return false;  // если упало - токен плохой
        }
    }
}