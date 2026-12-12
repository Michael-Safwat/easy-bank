package com.mike.easy_bank.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.encrypt.AesGcmBytesEncryptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;


@Configuration
public class CryptoConfig {
    @Value("${app.security.encryption-password}")
    private String encryptionPassword;

    @Value("${app.security.encryption-salt}")
    private String encryptionSalt;

    @Value("${app.security.hmac-secret}")
    private String hmacSecret;

    public static final String HMAC_ALGORITHM = "HmacSHA256";


    @Bean
    public AesGcmBytesEncryptor aesGcmBytesEncryptor() {
        return AesGcmBytesEncryptor.withPassword(encryptionPassword, encryptionSalt).build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecretKey secretKeySpec() {
        return new SecretKeySpec(
                hmacSecret.getBytes(StandardCharsets.UTF_8),
                HMAC_ALGORITHM
        );
    }
}
