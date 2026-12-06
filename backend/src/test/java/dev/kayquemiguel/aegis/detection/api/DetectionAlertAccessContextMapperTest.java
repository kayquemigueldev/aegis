package dev.kayquemiguel.aegis.detection.api;

import dev.kayquemiguel.aegis.security.SensorAccessPolicy;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Arrays;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DetectionAlertAccessContextMapperTest {

    private final DetectionAlertAccessContextMapper mapper =
            new DetectionAlertAccessContextMapper(
                    new SensorAccessPolicy()
            );

    private static UsernamePasswordAuthenticationToken principal(
            String... authorities
    ) {
        return new UsernamePasswordAuthenticationToken(
                "test-user",
                "unused",
                Arrays.stream(authorities)
                        .map(SimpleGrantedAuthority::new)
                        .toList()
        );
    }

    @Test
    void shouldMapAdministratorPermission() {
        var context = mapper.from(
                principal("ROLE_ADMIN")
        );

        assertTrue(context.admin());
        assertFalse(context.analyst());
        assertTrue(context.canRead("any-sensor"));
    }

    @Test
    void shouldMapAnalystSensorScope() {
        var context = mapper.from(
                principal(
                        "ROLE_ANALYST",
                        "SENSOR:sensor-allowed"
                )
        );

        assertFalse(context.admin());
        assertTrue(context.analyst());

        assertEquals(
                Set.of("sensor-allowed"),
                context.permittedSensors()
        );

        assertTrue(context.canRead("sensor-allowed"));
        assertFalse(context.canRead("sensor-denied"));
    }

    @Test
    void shouldNotGrantReadToSensorOnlyPrincipal() {
        var context = mapper.from(
                principal(
                        "ROLE_SENSOR",
                        "SENSOR:sensor-allowed"
                )
        );

        assertFalse(context.admin());
        assertFalse(context.analyst());
        assertFalse(context.canRead("sensor-allowed"));
    }

    @Test
    void shouldRejectUnauthenticatedRoleClaims() {
        var authentication = principal(
                "ROLE_ADMIN",
                "SENSOR:sensor-allowed"
        );

        authentication.setAuthenticated(false);

        var context = mapper.from(authentication);

        assertFalse(context.admin());
        assertFalse(context.analyst());
        assertTrue(context.permittedSensors().isEmpty());
        assertFalse(context.canRead("sensor-allowed"));
    }

    @Test
    void shouldHandleMissingAuthentication() {
        var context = mapper.from(null);

        assertFalse(context.admin());
        assertFalse(context.analyst());
        assertTrue(context.permittedSensors().isEmpty());
        assertFalse(context.canRead("sensor-a"));
    }
}
