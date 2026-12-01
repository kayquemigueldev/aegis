package dev.kayquemiguel.aegis.security;

import dev.kayquemiguel.aegis.security.application.AdminUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import dev.kayquemiguel.aegis.security.application.AdminUserException;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "aegis.security.mode=database",
        "aegis.bootstrap.admin.username=",
        "aegis.bootstrap.admin.password="
})
class AdminPasswordRollbackIntegrationTest {

    @Autowired
    private AdminUserService service;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PasswordEncoder encoder;

    @Test
    void rejectedPasswordChangeMustNotPersistAudit()
            throws Exception {

        UUID id = UUID.randomUUID();
        String username = "rollback-admin-" + id;

        String oldPassword = "ExistingAdminPassword2026!";
        String oldHash = encoder.encode(oldPassword);

        jdbc.update(
                """
                INSERT INTO aegis_users (
                    id, username, password_hash,
                    role, enabled
                )
                VALUES (?, ?, ?, 'ADMIN', TRUE)
                """,
                id,
                username,
                oldHash
        );

        SecurityContext previous =
                SecurityContextHolder.getContext();

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        List.of(new SimpleGrantedAuthority(
                                "ROLE_ADMIN"
                        ))
                )
        );

        SecurityContextHolder.setContext(context);

        try {
            AdminUserException exception =
                    assertThrows(
                            AdminUserException.class,
                            () -> service.changeOwnPassword(
                                    username,
                                    "IncorrectCurrentPassword2026!",
                                    "DifferentAdminPassword2026!"
                            )
                    );

            assertEquals(
                    AdminUserException.Reason.INVALID_REQUEST,
                    exception.reason()
            );

            assertEquals(
                    "Current password is incorrect",
                    exception.getMessage()
            );

            Long auditCount = jdbc.queryForObject(
                    """
                    SELECT COUNT(*)
                    FROM aegis_security_audit_log
                    WHERE action = 'ADMIN_PASSWORD_CHANGED'
                      AND target_user_id = ?
                    """,
                    Long.class,
                    id
            );

            assertEquals(0L, auditCount);

            String storedHash = jdbc.queryForObject(
                    """
                    SELECT password_hash
                    FROM aegis_users
                    WHERE id = ?
                    """,
                    String.class,
                    id
            );

            assertEquals(oldHash, storedHash);

        } finally {
            SecurityContextHolder.setContext(previous);

            jdbc.update(
                    """
                    DELETE FROM aegis_security_audit_log
                    WHERE target_user_id = ?
                    """,
                    id
            );

            jdbc.update(
                    "DELETE FROM aegis_users WHERE id = ?",
                    id
            );
        }
    }
}
