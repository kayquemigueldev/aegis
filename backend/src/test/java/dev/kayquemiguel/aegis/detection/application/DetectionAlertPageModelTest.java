package dev.kayquemiguel.aegis.detection.application;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DetectionAlertPageModelTest {

    @Test
    void shouldPreservePageRequestParameters() {
        var request = new DetectionAlertPageRequest(2, 20);

        assertEquals(2, request.page());
        assertEquals(20, request.size());
    }

    @Test
    void shouldRejectNegativePage() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new DetectionAlertPageRequest(-1, 20)
        );
    }

    @Test
    void shouldRejectNonPositivePageSize() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new DetectionAlertPageRequest(0, 0)
        );
    }

    @Test
    void shouldPreserveEmptyPageMetadata() {
        var request = new DetectionAlertPageRequest(3, 20);

        DetectionAlertPage<String> result =
                DetectionAlertPage.empty(request);

        assertTrue(result.content().isEmpty());
        assertEquals(3, result.page());
        assertEquals(20, result.size());
        assertEquals(0L, result.totalElements());
        assertEquals(0, result.totalPages());
        assertTrue(result.last());
    }

    @Test
    void shouldDefensivelyCopyPageContent() {
        var original = new ArrayList<>(
                List.of("alert-1")
        );

        var result = new DetectionAlertPage<>(
                original,
                0,
                20,
                1L,
                1,
                true
        );

        original.add("alert-2");

        assertEquals(
                List.of("alert-1"),
                result.content()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> result.content().add("alert-3")
        );
    }
}
