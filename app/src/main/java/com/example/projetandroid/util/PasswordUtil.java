package com.example.projetandroid.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Hachage SHA-256 des mots de passe (jamais stockés en clair). */
public final class PasswordUtil {
    private PasswordUtil() { }

    public static String hash(String password) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
