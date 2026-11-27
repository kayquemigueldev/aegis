package dev.kayquemiguel.aegis.security.application;

import java.util.UUID;

public interface AdminUserWritePort {

    void insertAnalyst(
            UUID id,
            String username,
            String passwordHash
    );
}
