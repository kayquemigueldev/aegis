package dev.kayquemiguel.aegis.security.application;

/**
 * Trusted server-side source for the administrator
 * responsible for a security audit event.
 */
public interface SecurityAuditActorPort {

    String requireAdminUsername();
}
