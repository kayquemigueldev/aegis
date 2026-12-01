package dev.kayquemiguel.aegis.security.persistence;

import dev.kayquemiguel.aegis.security.application.AdminUserReadPort;
import dev.kayquemiguel.aegis.security.application.AdminUserView;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcAdminUserReadAdapter
        implements AdminUserReadPort {

    private final JdbcTemplate jdbc;

    public JdbcAdminUserReadAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<AdminUserView> listUsers() {
        return jdbc.query(
                """
                SELECT id, username, role, enabled
                FROM aegis_users
                ORDER BY username
                LIMIT 100
                """,
                (rs, rowNum) -> {
                    UUID id = rs.getObject(
                            "id", UUID.class
                    );

                    return new AdminUserView(
                            id,
                            rs.getString("username"),
                            rs.getString("role"),
                            rs.getBoolean("enabled"),
                            sensorsOf(id)
                    );
                }
        );
    }

    @Override
    public List<String> sensorsOf(UUID userId) {
        return jdbc.queryForList(
                """
                SELECT sensor_id
                FROM aegis_user_sensors
                WHERE user_id = ?
                ORDER BY sensor_id
                """,
                String.class,
                userId
        );
    }

    @Override
    public Optional<AdminUserView> findUser(UUID userId) {
        try {
            return Optional.ofNullable(jdbc.queryForObject(
                    """
                    SELECT id, username, role, enabled
                    FROM aegis_users
                    WHERE id = ?
                    """,
                    (rs, rowNum) -> new AdminUserView(
                            rs.getObject(
                                    "id", UUID.class
                            ),
                            rs.getString("username"),
                            rs.getString("role"),
                            rs.getBoolean("enabled"),
                            sensorsOf(userId)
                    ),
                    userId
            ));
        } catch (EmptyResultDataAccessException ex) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> activeAdminPasswordHash(String username) {
        try {
            return Optional.ofNullable(jdbc.queryForObject(
                    """
                    SELECT password_hash
                    FROM aegis_users
                    WHERE username = ?
                      AND enabled = TRUE
                      AND role = 'ADMIN'
                    """,
                    String.class,
                    username
            ));
        } catch (EmptyResultDataAccessException ex) {
            return Optional.empty();
        }
    }

    @Override
    public UUID findAdminIdByUsername(String username) {
        return jdbc.queryForObject(
                """
                SELECT id
                FROM aegis_users
                WHERE username = ?
                  AND role = 'ADMIN'
                """,
                UUID.class,
                username
        );
    }
}
