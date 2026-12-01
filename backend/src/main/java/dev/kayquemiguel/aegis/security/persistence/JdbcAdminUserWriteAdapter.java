package dev.kayquemiguel.aegis.security.persistence;

import dev.kayquemiguel.aegis.security.application.AdminUserException;
import dev.kayquemiguel.aegis.security.application.AdminUserWritePort;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Set;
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
        try {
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
        } catch (DuplicateKeyException ex) {
            throw new AdminUserException(
                    AdminUserException.Reason.CONFLICT,
                    "Username already exists"
            );
        }
    }

    @Override
    public void insertSensors(
            UUID userId,
            Set<String> sensors
    ) {
        for (String sensorId : sensors) {
            jdbc.update(
                    """
                    INSERT INTO aegis_user_sensors (
                        user_id, sensor_id
                    )
                    VALUES (?, ?)
                    """,
                    userId,
                    sensorId
            );
        }
    }

    @Override
    public void deleteSensors(UUID userId) {
        jdbc.update(
                """
                DELETE FROM aegis_user_sensors
                WHERE user_id = ?
                """,
                userId
        );
    }

    @Override
    public int setAnalystEnabled(UUID userId, boolean enabled) {
        return jdbc.update(
                """
                UPDATE aegis_users
                SET enabled = ?
                WHERE id = ?
                  AND role = 'ANALYST'
                """,
                enabled,
                userId
        );
    }

    @Override
    public int updateAdminPassword(
            String username,
            String existingHash,
            String newPasswordHash
    ) {
        return jdbc.update(
                """
                UPDATE aegis_users
                SET password_hash = ?
                WHERE username = ?
                  AND password_hash = ?
                  AND enabled = TRUE
                  AND role = 'ADMIN'
                """,
                newPasswordHash,
                username,
                existingHash
        );
    }
}
