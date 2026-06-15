package com.campus.express.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;

@Component
public class PickupCodeUtil {

    private final SecretKeySpec keySpec;
    private final Set<String> usedCodes = new HashSet<>();
    private final SecureRandom random = new SecureRandom();

    public PickupCodeUtil(@Value("${app.pickup-code.secret}") String secret) {
        byte[] key = secret.getBytes(StandardCharsets.UTF_8);
        byte[] aesKey = new byte[16];
        System.arraycopy(key, 0, aesKey, 0, Math.min(key.length, 16));
        this.keySpec = new SecretKeySpec(aesKey, "AES");
    }

    public String generateCode() {
        String code;
        do {
            code = String.format("%06d", random.nextInt(1_000_000));
        } while (usedCodes.contains(code));
        usedCodes.add(code);
        return code;
    }

    public String encrypt(String code) {
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            byte[] encrypted = cipher.doFinal(code.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new RuntimeException("取件码加密失败", e);
        }
    }

    public String decrypt(String encrypted) {
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            byte[] decoded = Base64.getDecoder().decode(encrypted);
            return new String(cipher.doFinal(decoded), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("取件码解密失败", e);
        }
    }

    public boolean matches(String encrypted, String plainCode) {
        try {
            return decrypt(encrypted).equals(plainCode);
        } catch (Exception e) {
            return false;
        }
    }
}
