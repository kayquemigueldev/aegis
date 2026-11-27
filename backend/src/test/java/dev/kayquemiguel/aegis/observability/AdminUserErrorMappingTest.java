package dev.kayquemiguel.aegis.observability;

import dev.kayquemiguel.aegis.security.application.AdminUserException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class AdminUserErrorMappingTest {

    private final ApiExceptionHandler handler =
            new ApiExceptionHandler();

    @Test
    void shouldPreserveBadRequestContract() {
        assertEquivalent(
                AdminUserException.Reason.INVALID_REQUEST,
                HttpStatus.BAD_REQUEST
        );
    }

    @Test
    void shouldPreserveForbiddenContract() {
        assertEquivalent(
                AdminUserException.Reason.FORBIDDEN,
                HttpStatus.FORBIDDEN
        );
    }

    @Test
    void shouldPreserveNotFoundContract() {
        assertEquivalent(
                AdminUserException.Reason.NOT_FOUND,
                HttpStatus.NOT_FOUND
        );
    }

    @Test
    void shouldPreserveConflictContract() {
        assertEquivalent(
                AdminUserException.Reason.CONFLICT,
                HttpStatus.CONFLICT
        );
    }

    private void assertEquivalent(
            AdminUserException.Reason reason,
            HttpStatus status
    ) {
        MockHttpServletRequest request =
                new MockHttpServletRequest(
                        "POST",
                        "/api/v1/admin/users"
                );

        var previous = handler.statusException(
                new ResponseStatusException(
                        status,
                        "Internal original detail"
                ),
                request
        );

        var current = handler.adminUserException(
                new AdminUserException(
                        reason,
                        "Different internal detail"
                ),
                request
        );

        assertEquals(status, current.getStatusCode());
        assertEquals(previous.getStatusCode(),
                     current.getStatusCode());
        assertNotNull(current.getBody());
        assertEquals(previous.getBody(), current.getBody());
    }
}
