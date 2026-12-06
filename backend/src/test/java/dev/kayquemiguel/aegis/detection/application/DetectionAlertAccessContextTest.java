package dev.kayquemiguel.aegis.detection.application;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DetectionAlertAccessContextTest {

    @Test
    void shouldAllowAdminToReadAnySensor() {
        var context = new DetectionAlertAccessContext(
                true, false, Set.of()
        );

        assertTrue(context.canRead("sensor-a"));
        assertTrue(context.canRead("sensor-b"));
    }

    @Test
    void shouldRestrictAnalystToAssignedSensors() {
        var context = new DetectionAlertAccessContext(
                false, true, Set.of("sensor-allowed")
        );

        assertTrue(context.canRead("sensor-allowed"));
        assertFalse(context.canRead("sensor-denied"));
    }

    @Test
    void shouldDenySensorOnlyPrincipal() {
        var context = new DetectionAlertAccessContext(
                false, false, Set.of("sensor-allowed")
        );

        assertFalse(context.canRead("sensor-allowed"));
    }

    @Test
    void shouldRejectNullSensorForAnalyst() {
        var context = new DetectionAlertAccessContext(
                false, true, Set.of("sensor-allowed")
        );

        assertFalse(context.canRead(null));
    }

    @Test
    void shouldDefensivelyCopyAssignedSensors() {
        var sensors = new HashSet<>(
                Set.of("sensor-a")
        );

        var context = new DetectionAlertAccessContext(
                false, true, sensors
        );

        sensors.add("sensor-b");

        assertTrue(context.canRead("sensor-a"));
        assertFalse(context.canRead("sensor-b"));

        assertThrows(
                UnsupportedOperationException.class,
                () -> context.permittedSensors().add("sensor-c")
        );
    }

    @Test
    void shouldRejectNullPermissionCollection() {
        assertThrows(
                NullPointerException.class,
                () -> new DetectionAlertAccessContext(
                        false, true, null
                )
        );
    }
}
