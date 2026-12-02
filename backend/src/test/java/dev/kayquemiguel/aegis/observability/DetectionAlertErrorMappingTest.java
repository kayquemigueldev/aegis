package dev.kayquemiguel.aegis.observability;

import dev.kayquemiguel.aegis.detection.application.DetectionAlertAccessDeniedException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class DetectionAlertErrorMappingTest {

    private final ApiExceptionHandler handler =
            new ApiExceptionHandler();

    @Test
    void shouldPreserveForbiddenContract() {
        MockHttpServletRequest request =
                new MockHttpServletRequest(
                        "GET",
                        "/api/v1/alerts"
                );

        request.setAttribute(
                CorrelationIdFilter.ATTRIBUTE,
                "test-correlation-id"
        );

        var previous = handler.statusException(
                new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Alert access denied"
                ),
                request
        );

        var current = handler.detectionAlertAccessDenied(
                new DetectionAlertAccessDeniedException(
                        "Alert access denied"
                ),
                request
        );

        assertEquals(
                HttpStatus.FORBIDDEN,
                current.getStatusCode()
        );

        assertEquals(
                previous.getBody(),
                current.getBody()
        );

        assertNotNull(current.getBody());

        assertEquals(
                "REQUEST_ERROR",
                current.getBody().code()
        );

        assertEquals(
                "Request could not be completed",
                current.getBody().message()
        );

        assertEquals(
                "test-correlation-id",
                current.getBody().correlationId()
        );
    }
}
