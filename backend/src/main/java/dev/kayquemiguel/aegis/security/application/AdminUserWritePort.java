package dev.kayquemiguel.aegis.security.application;

import java.util.Set;
import java.util.UUID;

public interface AdminUserWritePort {

    void insertAnalyst(
            UUID id,
            String username,
            String passwordHash
    );

    void insertSensors(UUID userId, Set<String> sensors);

    void deleteSensors(UUID userId);

    int setAnalystEnabled(UUID userId, boolean enabled);

    int updateAdminPassword(
            String username,
            String existingHash,
            String newPasswordHash
    );
}
