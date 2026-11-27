package dev.kayquemiguel.aegis.security.application;

import java.util.List;
import java.util.UUID;

public interface AdminUserReadPort {

    List<AdminUserView> listUsers();

    List<String> sensorsOf(UUID userId);
    AdminUserView findUser(UUID userId);

    String activeAdminPasswordHash(String username);

    UUID findAdminIdByUsername(String username);
}
