package dev.kayquemiguel.aegis.security;

public final class SensorAccessDeniedException
        extends RuntimeException {

    public SensorAccessDeniedException(String message) {
        super(message);
    }
}
