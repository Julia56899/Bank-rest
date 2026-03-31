package com.example.bankrest.auth;

import io.jsonwebtoken.Jwts;          // главный класс для работы с JWT
import io.jsonwebtoken.SignatureAlgorithm; // алгоритм шифрования (HS256)
import org.springframework.stereotype.Service; // чтобы Spring знал, что это сервис
import java.util.Date;                // для работы с датами (создание, истечение)

@Service  // говорим Spring: "это сервис, создай один объект и используй везде"
public class JwtService {

    // секретный ключ — подпись токена. Кто его знает — может создать поддельный токен
    private final String SECRET_KEY = "bankRestSecretKey2026";

    // время жизни токена в миллисекундах (86400000 = 24 часа)
    private final long EXPIRATION_TIME = 86400000;

    // метод создания токена
    public String generateToken(String email, String role) {
        return Jwts.builder()                    // начинаем строить токен
                .setSubject(email)               // в токен кладём email пользователя
                .claim("role", role)             // добавляем поле role (для проверки прав)
                .setIssuedAt(new Date())         // время создания токена (сейчас)
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // время, когда токен умрёт (сейчас + 24 часа)
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY) // подписываем токен секретным ключом
                .compact();                      // превращаем всё в строку
    }

    // получить email из токена
    public String getEmailFromToken(String token) {
        return Jwts.parser()                     // берём парсер
                .setSigningKey(SECRET_KEY)       // говорим: "вот ключ, проверь подпись"
                .parseClaimsJws(token)           // разбираем токен
                .getBody()                       // получаем тело (все данные)
                .getSubject();                   // берём поле subject (там email)
    }

    // проверить, живой ли токен
    public boolean isTokenValid(String token) {
        try {
            Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token);
            return true;  // если не упало — токен валидный
        } catch (Exception e) {
            return false; // если упало — токен просрочен или поддельный
        }
    }
}
