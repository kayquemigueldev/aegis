package dev.kayquemiguel.aegis.security.infrastructure;

import dev.kayquemiguel.aegis.security.application.AdminPasswordHashPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public final class SpringSecurityPasswordHashAdapter
        implements AdminPasswordHashPort {

    private final PasswordEncoder delegate;

    public SpringSecurityPasswordHashAdapter(
            PasswordEncoder delegate
    ) {
        this.delegate = delegate;
    }

    @Override
    public String encode(String rawPassword) {
        return delegate.encode(rawPassword);
    }

    @Override
    public boolean matches(
            String rawPassword,
            String encodedPassword
    ) {
        return delegate.matches(
                rawPassword,
                encodedPassword
        );
    }
}
