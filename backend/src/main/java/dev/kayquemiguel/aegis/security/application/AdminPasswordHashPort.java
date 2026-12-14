package dev.kayquemiguel.aegis.security.application;

/**
 * Application contract for password hashing
 * and verification.
 */
public interface AdminPasswordHashPort {

    String encode(String rawPassword);

    boolean matches(
            String rawPassword,
            String encodedPassword
    );
}
