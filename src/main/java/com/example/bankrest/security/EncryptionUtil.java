package com.example.bankrest.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

// утилита для шифрования и расшифровки номеров карт
// используем AES — симметричный алгоритм: один ключ и для шифрования, и для расшифровки
@Component
public class EncryptionUtil {

    // ключ берём из application.properties, чтобы не хранить его прямо в коде
    @Value("${card.encryption.key}")
    private String secretKey;

    // зашифровать строку — используется при сохранении карты в БД
    public String encrypt(String data) {
        try {
            SecretKeySpec key = buildKey();
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] encrypted = cipher.doFinal(data.getBytes());
            // переводим байты в Base64 строку — чтобы можно было хранить в VARCHAR
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new RuntimeException("Failed to encrypt card number", e);
        }
    }

    // расшифровать строку — используется при чтении карты из БД
    public String decrypt(String encryptedData) {
        try {
            SecretKeySpec key = buildKey();
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, key);
            byte[] decoded = Base64.getDecoder().decode(encryptedData);
            return new String(cipher.doFinal(decoded));
        } catch (Exception e) {
            throw new RuntimeException("Failed to decrypt card number", e);
        }
    }

    // AES требует ключ ровно 16 байт — обрезаем или дополняем пробелами
    private SecretKeySpec buildKey() {
        byte[] keyBytes = new byte[16];
        byte[] secretBytes = secretKey.getBytes();
        System.arraycopy(secretBytes, 0, keyBytes, 0, Math.min(secretBytes.length, keyBytes.length));
        return new SecretKeySpec(keyBytes, "AES");
    }
}
