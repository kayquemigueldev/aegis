package dev.kayquemiguel.aegis.security.application;

import java.util.function.Supplier;

/**
 * Transaction boundary for administrative operations.
 *
 * Infrastructure owns transaction management.
 */
public interface AdminTransactionPort {

    <T> T required(Supplier<T> operation);

    void required(Runnable operation);

    <T> T readOnly(Supplier<T> operation);

    void mandatory(Runnable operation);
}
