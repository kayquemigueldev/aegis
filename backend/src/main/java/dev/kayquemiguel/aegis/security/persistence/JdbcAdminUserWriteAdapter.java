package dev.kayquemiguel.aegis.security.persistence;

import dev.kayquemiguel.aegis.security.application.AdminUserWritePort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class JdbcAdminUserWriteAdapter implements AdminUserWritePort {

    private final JdbcTemplate jdbc;

    public JdbcAdminUserWriteAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void insertAnalyst(
            UUID id,
            String username,
            String passwordHash
    ) {
        jdbc.update(
                    """
                    INSERT INTO aegis_users (
                        id, username, password_hash,
                        role, enabled
                    )
                    VALUES (?, ?, ?, 'ANALYST', TRUE)
                    """,
                    id,
                    username,
                    passwordHash
            );
    }
}
