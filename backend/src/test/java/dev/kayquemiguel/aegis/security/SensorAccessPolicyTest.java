package dev.kayquemiguel.aegis.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class SensorAccessPolicyTest {

    private final SensorAccessPolicy policy = new SensorAccessPolicy();

    private static Authentication principal(String... authorities) {
        return new UsernamePasswordAuthenticationToken(
                "tester",
                "unused",
                Arrays.stream(authorities)
                        .map(SimpleGrantedAuthority::new)
                        .toList()
        );
    }

    @Test
    void shouldAllowAdministratorForAnySensor() {
        assertDoesNotThrow(
                () -> policy.requireRead(
                        principal("ROLE_ADMIN"),
                        "any-sensor"
                )
        );
    }

    @Test
    void shouldAllowAnalystOnlyForAssignedSensor() {
        Authentication analyst = principal(
                "ROLE_ANALYST",
                "SENSOR:allowed"
        );

        assertDoesNotThrow(
                () -> policy.requireRead(analyst, "allowed")
        );

        var exception = assertThrows(
                SensorAccessDeniedException.class,
                () -> policy.requireRead(analyst, "denied")
        );

        assertEquals(
                "Sensor access denied",
                exception.getMessage()
        );
    }

    @Test
    void shouldDenySensorRoleWithoutAnalystPermission() {
        Authentication sensor = principal(
                "ROLE_SENSOR",
                "SENSOR:allowed"
        );

        assertThrows(
                SensorAccessDeniedException.class,
                () -> policy.requireRead(sensor, "allowed")
        );
    }

    @Test
    void shouldDenyMissingAuthentication() {
        assertThrows(
                SensorAccessDeniedException.class,
                () -> policy.requireRead(null, "allowed")
        );
    }
}
