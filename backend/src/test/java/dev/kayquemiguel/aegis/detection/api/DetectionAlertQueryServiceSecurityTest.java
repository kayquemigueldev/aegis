package dev.kayquemiguel.aegis.detection.api;

import dev.kayquemiguel.aegis.detection.application.DetectionAlertAccessContext;
import dev.kayquemiguel.aegis.detection.application.DetectionAlertAccessDeniedException;
import dev.kayquemiguel.aegis.detection.application.DetectionAlertPage;
import dev.kayquemiguel.aegis.detection.application.DetectionAlertPageRequest;
import dev.kayquemiguel.aegis.detection.application.DetectionAlertQueryService;
import dev.kayquemiguel.aegis.detection.application.DetectionAlertReadPort;
import dev.kayquemiguel.aegis.detection.application.DetectionAlertView;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DetectionAlertQueryServiceSecurityTest {

    @Test
    void sensorOnlyContextCannotQueryAlertsInternally() {
        DetectionAlertReadPort readPort =
                mock(DetectionAlertReadPort.class);

        var service = new DetectionAlertQueryService(readPort);

        var context = new DetectionAlertAccessContext(
                false,
                false,
                Set.of("sensor-allowed")
        );

        var exception = assertThrows(
                DetectionAlertAccessDeniedException.class,
                () -> service.search(
                        null, null, 0, 20, context
                )
        );

        assertEquals(
                "Alert access denied",
                exception.getMessage()
        );

        verifyNoInteractions(readPort);
    }

    @Test
    void shouldDenyMissingAccessContext() {
        DetectionAlertReadPort readPort =
                mock(DetectionAlertReadPort.class);

        var service = new DetectionAlertQueryService(readPort);

        assertThrows(
                DetectionAlertAccessDeniedException.class,
                () -> service.search(
                        null, null, 0, 20, null
                )
        );

        verifyNoInteractions(readPort);
    }

    @Test
    void shouldDenyUnauthorizedExplicitSensor() {
        DetectionAlertReadPort readPort =
                mock(DetectionAlertReadPort.class);

        var service = new DetectionAlertQueryService(readPort);

        var context = new DetectionAlertAccessContext(
                false,
                true,
                Set.of("sensor-allowed")
        );

        var exception = assertThrows(
                DetectionAlertAccessDeniedException.class,
                () -> service.search(
                        "sensor-denied",
                        null,
                        0,
                        20,
                        context
                )
        );

        assertEquals(
                "Sensor access denied",
                exception.getMessage()
        );

        verifyNoInteractions(readPort);
    }

    @Test
    void shouldReturnEmptyPageWithoutSensorPermissions() {
        DetectionAlertReadPort readPort =
                mock(DetectionAlertReadPort.class);

        var service = new DetectionAlertQueryService(readPort);

        var context = new DetectionAlertAccessContext(
                false,
                true,
                Set.of()
        );

        var page = service.search(
                null, null, 0, 20, context
        );

        assertTrue(page.content().isEmpty());
        assertEquals(0, page.totalElements());
        assertEquals(0, page.totalPages());
        assertTrue(page.last());

        verifyNoInteractions(readPort);
    }

    @Test
    void shouldAllowAdministratorGlobalQuery() {
        DetectionAlertReadPort readPort =
                mock(DetectionAlertReadPort.class);

        var service = new DetectionAlertQueryService(readPort);

        var context = new DetectionAlertAccessContext(
                true,
                false,
                Set.of()
        );

        var request = new DetectionAlertPageRequest(0, 20);

        DetectionAlertPage<DetectionAlertView> expected =
                DetectionAlertPage.empty(request);

        when(readPort.findAll(request)).thenReturn(expected);

        var result = service.search(
                null, null, 0, 20, context
        );

        assertSame(expected, result);
        verify(readPort).findAll(request);
        verifyNoMoreInteractions(readPort);
    }
}
