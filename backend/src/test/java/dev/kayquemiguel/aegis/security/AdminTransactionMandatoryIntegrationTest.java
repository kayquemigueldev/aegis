package dev.kayquemiguel.aegis.security;

import dev.kayquemiguel.aegis.security.application.AdminTransactionPort;
import dev.kayquemiguel.aegis.security.application.SecurityAuditService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "aegis.security.mode=database",
        "aegis.bootstrap.admin.username=",
        "aegis.bootstrap.admin.password="
})
class AdminTransactionMandatoryIntegrationTest {

    @Autowired
    private AdminTransactionPort transactions;

    @Autowired
    private SecurityAuditService audit;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void mandatoryMustRejectOperationWithoutExistingTransaction() {
        AtomicBoolean executed = new AtomicBoolean();

        assertThrows(
                IllegalTransactionStateException.class,
                () -> transactions.mandatory(
                        () -> executed.set(true)
                )
        );

        assertFalse(
                executed.get(),
                "MANDATORY must not execute without a transaction"
        );
    }

    @Test
    void mandatoryMustJoinOuterTransactionAndRollbackAudit() {
        String targetUsername =
                "mandatory-audit-" + UUID.randomUUID();

        SecurityContext previous =
                SecurityContextHolder.getContext();

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "mandatory-test-admin",
                        null,
                        List.of(
                                new SimpleGrantedAuthority(
                                        "ROLE_ADMIN"
                                )
                        )
                )
        );

        SecurityContextHolder.setContext(context);

        try {
            TransactionTemplate outer =
                    new TransactionTemplate(transactionManager);

            IllegalStateException failure = assertThrows(
                    IllegalStateException.class,
                    () -> outer.executeWithoutResult(status -> {

                        transactions.mandatory(() ->
                                audit.record(
                                        "USER_CREATED",
                                        null,
                                        targetUsername,
                                        "mandatory transaction integration test"
                                )
                        );

                        assertEquals(
                                1L,
                                auditCount(targetUsername),
                                "Audit must be visible inside transaction"
                        );

                        throw new IllegalStateException(
                                "intentional-mandatory-rollback"
                        );
                    })
            );

            assertEquals(
                    "intentional-mandatory-rollback",
                    failure.getMessage()
            );

            assertEquals(
                    0L,
                    auditCount(targetUsername),
                    "Audit must rollback with outer transaction"
            );

        } finally {
            SecurityContextHolder.setContext(previous);
        }
    }

    @Test
    void auditServiceMustRejectRecordWithoutTransaction() {
        String targetUsername =
                "without-transaction-" + UUID.randomUUID();

        assertThrows(
                IllegalTransactionStateException.class,
                () -> audit.record(
                        "USER_CREATED",
                        null,
                        targetUsername,
                        "must reject missing transaction"
                )
        );

        assertEquals(
                0L,
                auditCount(targetUsername),
                "Rejected audit must not create an event"
        );
    }

    private long auditCount(String targetUsername) {
        Long result = jdbc.queryForObject(
                """
                SELECT COUNT(*)
                FROM aegis_security_audit_log
                WHERE action = 'USER_CREATED'
                  AND target_username = ?
                """,
                Long.class,
                targetUsername
        );

        return java.util.Objects.requireNonNull(result);
    }
}
