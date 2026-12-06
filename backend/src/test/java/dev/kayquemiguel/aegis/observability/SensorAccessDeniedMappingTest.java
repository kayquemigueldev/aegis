package dev.kayquemiguel.aegis.observability;

import dev.kayquemiguel.aegis.security.SensorAccessDeniedException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class SensorAccessDeniedMappingTest {

    private final ApiExceptionHandler handler =
            new ApiExceptionHandler();

    @Test
    void shouldPreserveHttp403Contract() {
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
                        "Sensor access denied"
                ),
                request
        );

        var current = handler.sensorAccessDenied(
                new SensorAccessDeniedException(
                        "Sensor access denied"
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
