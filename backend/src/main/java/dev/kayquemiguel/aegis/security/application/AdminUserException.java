package dev.kayquemiguel.aegis.security.application;

import java.util.Objects;

public final class AdminUserException extends RuntimeException {

    public enum Reason {
        INVALID_REQUEST,
        FORBIDDEN,
        NOT_FOUND,
        CONFLICT
    }

    private final Reason reason;

    public AdminUserException(Reason reason, String message) {
        super(message);
        this.reason = Objects.requireNonNull(reason, "reason");
    }

    public Reason reason() {
        return reason;
    }
}
