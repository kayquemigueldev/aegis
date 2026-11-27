package dev.kayquemiguel.aegis.security.application;

import java.util.List;
import java.util.UUID;

public record AdminUserView(
        UUID id,
        String username,
        String role,
        boolean enabled,
        List<String> sensors
) {
}
