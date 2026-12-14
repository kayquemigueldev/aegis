package dev.kayquemiguel.aegis.security.infrastructure;

import dev.kayquemiguel.aegis.security.application.SecurityAuditActorPort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SpringSecurityAuditActorAdapter
        implements SecurityAuditActorPort {

    @Override
    public String requireAdminUsername() {
        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().isBlank()
                || authentication.getAuthorities()
                .stream()
                .noneMatch(authority ->
                        "ROLE_ADMIN".equals(
                                authority.getAuthority()
                        )
                )) {
            throw new IllegalStateException(
                    "Authenticated administrator required "
                            + "for audit recording"
            );
        }

        return authentication.getName();
    }
}
