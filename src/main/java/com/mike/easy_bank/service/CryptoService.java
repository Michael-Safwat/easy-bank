package com.mike.easy_bank.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.encrypt.AesGcmBytesEncryptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HexFormat;

import static com.mike.easy_bank.config.CryptoConfig.HMAC_ALGORITHM;

@Service
@RequiredArgsConstructor
public class CryptoService {

    private final AesGcmBytesEncryptor aesGcmBytesEncryptor;
    private final PasswordEncoder bcryptPasswordEncoder;
    private final SecretKey hmacKeySpec;

    public String hmacHash(String plainTextData) {
        if (plainTextData == null) return null;
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(hmacKeySpec);
            byte[] rawHmac = mac.doFinal(plainTextData.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(rawHmac);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("Failed to compute HMAC hash", e);
        }
    }

    public String aesEncrypt(String plainTextData) {
        if (plainTextData == null) return null;
        byte[] encryptedBytes = aesGcmBytesEncryptor.encrypt(plainTextData.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    public String aesDecrypt(String encryptedData) {
        if (encryptedData == null) return null;
        byte[] decodedData = aesGcmBytesEncryptor.decrypt(Base64.getDecoder().decode(encryptedData));
        return new String(decodedData, StandardCharsets.UTF_8);
    }

    public String bcryptHash(String plainTextData) {
        return (plainTextData == null) ? null : bcryptPasswordEncoder.encode(plainTextData);
    }

    public boolean hashMatch(String plainTextData, String encryptedData) {
        return plainTextData != null && encryptedData != null && bcryptPasswordEncoder.matches(plainTextData, encryptedData);
    }
}
