package dev.kayquemiguel.aegis.security.infrastructure;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SpringSecurityPasswordHashAdapterTest {

    @Test
    void shouldDelegateEncoding() {
        PasswordEncoder delegate = mock(PasswordEncoder.class);

        when(delegate.encode("secret"))
                .thenReturn("encoded-value");

        var adapter =
                new SpringSecurityPasswordHashAdapter(
                        delegate
                );

        assertEquals(
                "encoded-value",
                adapter.encode("secret")
        );

        verify(delegate).encode("secret");
    }

    @Test
    void shouldDelegateSuccessfulMatching() {
        PasswordEncoder delegate = mock(PasswordEncoder.class);

        when(delegate.matches("correct", "stored-hash"))
                .thenReturn(true);

        var adapter =
                new SpringSecurityPasswordHashAdapter(
                        delegate
                );

        assertTrue(
                adapter.matches("correct", "stored-hash")
        );

        verify(delegate).matches(
                "correct", "stored-hash"
        );
    }

    @Test
    void shouldDelegateFailedMatching() {
        PasswordEncoder delegate = mock(PasswordEncoder.class);

        when(delegate.matches("wrong", "stored-hash"))
                .thenReturn(false);

        var adapter =
                new SpringSecurityPasswordHashAdapter(
                        delegate
                );

        assertFalse(
                adapter.matches("wrong", "stored-hash")
        );

        verify(delegate).matches(
                "wrong", "stored-hash"
        );
    }
}
