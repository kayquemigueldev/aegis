package dev.kayquemiguel.aegis.security.application;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AdminUserReadPort {

    List<AdminUserView> listUsers();

    List<String> sensorsOf(UUID userId);
    Optional<AdminUserView> findUser(UUID userId);

    Optional<String> activeAdminPasswordHash(String username);

    UUID findAdminIdByUsername(String username);
}
