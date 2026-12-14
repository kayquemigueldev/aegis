package dev.kayquemiguel.aegis.security.infrastructure;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SpringSecurityAuditActorAdapterTest {

    private final SpringSecurityAuditActorAdapter adapter =
            new SpringSecurityAuditActorAdapter();

    private SecurityContext previous;

    @BeforeEach
    void saveContext() {
        previous = SecurityContextHolder.getContext();
    }

    @AfterEach
    void restoreContext() {
        SecurityContextHolder.setContext(previous);
    }

    @Test
    void shouldReturnAuthenticatedAdminUsername() {
        setAuthentication(
                authenticated("audit-admin", "ROLE_ADMIN")
        );

        assertEquals(
                "audit-admin",
                adapter.requireAdminUsername()
        );
    }

    @Test
    void shouldRejectMissingAuthentication() {
        SecurityContextHolder.clearContext();
        assertRejected();
    }

    @Test
    void shouldRejectUnauthenticatedUser() {
        setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "audit-admin", null
                )
        );
        assertRejected();
    }

    @Test
    void shouldRejectNonAdmin() {
        setAuthentication(
                authenticated("analyst", "ROLE_ANALYST")
        );
        assertRejected();
    }

    @Test
    void shouldRejectBlankUsername() {
        setAuthentication(
                authenticated(" ", "ROLE_ADMIN")
        );
        assertRejected();
    }

    private void assertRejected() {
        IllegalStateException error = assertThrows(
                IllegalStateException.class,
                adapter::requireAdminUsername
        );

        assertEquals(
                "Authenticated administrator required "
                        + "for audit recording",
                error.getMessage()
        );
    }

    private static Authentication authenticated(
            String username, String role
    ) {
        return new UsernamePasswordAuthenticationToken(
                username,
                null,
                List.of(new SimpleGrantedAuthority(role))
        );
    }

    private static void setAuthentication(
            Authentication authentication
    ) {
        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }
}
