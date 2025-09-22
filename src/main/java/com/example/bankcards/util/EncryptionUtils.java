package com.example.bankcards.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

@Slf4j
@Component
public class EncryptionUtils {

    @Value("${app.encryption.secret-key}")
    private String secretKey;

    @Value("${app.encryption.salt}")
    private String salt;

    private static final int GCM_NONCE_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 16;

    public String encrypt(String data) {
        try {
            log.debug("Шифрование данных, длина: {}", data.length());
            SecretKeySpec key = generateKey();
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            byte[] nonce = new byte[GCM_NONCE_LENGTH];
            new java.security.SecureRandom().nextBytes(nonce);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH * 8, nonce);
            cipher.init(Cipher.ENCRYPT_MODE, key, spec);
            byte[] encryptedBytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
            byte[] result = new byte[nonce.length + encryptedBytes.length];
            System.arraycopy(nonce, 0, result, 0, nonce.length);
            System.arraycopy(encryptedBytes, 0, result, nonce.length, encryptedBytes.length);
            return Base64.getEncoder().encodeToString(result);
        } catch (Exception e) {
            log.error("ошибка шифрования данных:", e);
            throw new RuntimeException("Ошибка при шифровании данных", e);
        }
    }

    public String decrypt(String encryptedData) {
        try {
            byte[] decodedBytes = Base64.getDecoder().decode(encryptedData);
            byte[] nonce = new byte[GCM_NONCE_LENGTH];
            byte[] encryptedBytes = new byte[decodedBytes.length - nonce.length];
            System.arraycopy(decodedBytes, 0, nonce, 0, nonce.length);
            System.arraycopy(decodedBytes, nonce.length, encryptedBytes, 0, encryptedBytes.length);
            SecretKeySpec key = generateKey();
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH * 8, nonce);
            cipher.init(Cipher.DECRYPT_MODE, key, spec);
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Ошибка при расшифровке данных", e);
            throw new RuntimeException("Ошибка при расшифровке данных", e);
        }
    }

    private SecretKeySpec generateKey() {
        try {
            String keyWithSalt = secretKey + salt;
            byte[] keyBytes = MessageDigest.getInstance("SHA-256").digest(keyWithSalt.getBytes(StandardCharsets.UTF_8));
            byte[] truncatedKey = new byte[16]; // AES-128
            System.arraycopy(keyBytes, 0, truncatedKey, 0, 16);
            return new SecretKeySpec(truncatedKey, "AES");
        } catch (Exception e) {
            log.error("ошибка генерации ключа", e);
            throw new RuntimeException("ошибка генерации ключа", e);
        }
    }
}