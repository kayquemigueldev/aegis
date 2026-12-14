package dev.kayquemiguel.aegis.security.infrastructure;

import org.junit.jupiter.api.Test;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SpringAdminTransactionAdapterTest {

    @Test
    void requiredMustUseWritableTransaction() {
        PlatformTransactionManager manager =
                mock(PlatformTransactionManager.class);

        TransactionStatus status = mock(TransactionStatus.class);

        when(manager.getTransaction(
                any(TransactionDefinition.class)
        )).thenAnswer(invocation -> {
            TransactionDefinition definition =
                    invocation.getArgument(0);

            assertFalse(definition.isReadOnly());

            assertEquals(
                    TransactionDefinition.PROPAGATION_REQUIRED,
                    definition.getPropagationBehavior()
            );

            return status;
        });

        var adapter =
                new SpringAdminTransactionAdapter(manager);

        String result = adapter.required(
                () -> "transaction-result"
        );

        assertEquals("transaction-result", result);
        verify(manager).commit(status);
        verify(manager, never()).rollback(status);
    }

    @Test
    void readOnlyMustUseReadOnlyTransaction() {
        PlatformTransactionManager manager =
                mock(PlatformTransactionManager.class);

        TransactionStatus status = mock(TransactionStatus.class);

        when(manager.getTransaction(
                any(TransactionDefinition.class)
        )).thenAnswer(invocation -> {
            TransactionDefinition definition =
                    invocation.getArgument(0);

            assertTrue(definition.isReadOnly());

            assertEquals(
                    TransactionDefinition.PROPAGATION_REQUIRED,
                    definition.getPropagationBehavior()
            );

            return status;
        });

        var adapter =
                new SpringAdminTransactionAdapter(manager);

        assertEquals(
                "read-result",
                adapter.readOnly(() -> "read-result")
        );

        verify(manager).commit(status);
    }

    @Test
    void requiredRunnableMustCommit() {
        PlatformTransactionManager manager =
                mock(PlatformTransactionManager.class);

        TransactionStatus status = mock(TransactionStatus.class);

        when(manager.getTransaction(
                any(TransactionDefinition.class)
        )).thenReturn(status);

        var adapter =
                new SpringAdminTransactionAdapter(manager);

        AtomicBoolean executed = new AtomicBoolean();

        adapter.required(
                () -> executed.set(true)
        );

        assertTrue(executed.get());
        verify(manager).commit(status);
        verify(manager, never()).rollback(status);
    }

    @Test
    void requiredMustRollbackOnRuntimeFailure() {
        PlatformTransactionManager manager =
                mock(PlatformTransactionManager.class);

        TransactionStatus status = mock(TransactionStatus.class);

        when(manager.getTransaction(
                any(TransactionDefinition.class)
        )).thenReturn(status);

        var adapter =
                new SpringAdminTransactionAdapter(manager);

        Supplier<String> operation = () -> {
            throw new IllegalStateException(
                    "intentional-rollback"
            );
        };

        IllegalStateException failure = assertThrows(
                IllegalStateException.class,
                () -> adapter.required(operation)
        );

        assertEquals(
                "intentional-rollback",
                failure.getMessage()
        );

        verify(manager).rollback(status);
        verify(manager, never()).commit(status);
    }

    @Test
    void mandatoryMustUseMandatoryPropagation() {
        PlatformTransactionManager manager =
                mock(PlatformTransactionManager.class);

        TransactionStatus status = mock(TransactionStatus.class);

        when(manager.getTransaction(
                any(TransactionDefinition.class)
        )).thenAnswer(invocation -> {
            TransactionDefinition definition =
                    invocation.getArgument(0);

            assertEquals(
                    TransactionDefinition.PROPAGATION_MANDATORY,
                    definition.getPropagationBehavior()
            );

            assertFalse(definition.isReadOnly());

            return status;
        });

        var adapter =
                new SpringAdminTransactionAdapter(manager);

        AtomicBoolean executed = new AtomicBoolean();

        adapter.mandatory(
                () -> executed.set(true)
        );

        assertTrue(executed.get());
        verify(manager).commit(status);
        verify(manager, never()).rollback(status);
    }

    @Test
    void mandatoryMustPropagateMissingTransactionFailure() {
        PlatformTransactionManager manager =
                mock(PlatformTransactionManager.class);

        when(manager.getTransaction(
                any(TransactionDefinition.class)
        )).thenThrow(
                new IllegalTransactionStateException(
                        "Existing transaction required"
                )
        );

        var adapter =
                new SpringAdminTransactionAdapter(manager);

        AtomicBoolean executed = new AtomicBoolean();

        assertThrows(
                IllegalTransactionStateException.class,
                () -> adapter.mandatory(
                        () -> executed.set(true)
                )
        );

        assertFalse(executed.get());
        verify(manager, never()).commit(any());
        verify(manager, never()).rollback(any());
    }

    @Test
    void mandatoryMustRollbackOnRuntimeFailure() {
        PlatformTransactionManager manager =
                mock(PlatformTransactionManager.class);

        TransactionStatus status = mock(TransactionStatus.class);

        when(manager.getTransaction(
                any(TransactionDefinition.class)
        )).thenReturn(status);

        var adapter =
                new SpringAdminTransactionAdapter(manager);

        IllegalStateException failure = assertThrows(
                IllegalStateException.class,
                () -> adapter.mandatory(() -> {
                    throw new IllegalStateException(
                            "intentional-mandatory-rollback"
                    );
                })
        );

        assertEquals(
                "intentional-mandatory-rollback",
                failure.getMessage()
        );

        verify(manager).rollback(status);
        verify(manager, never()).commit(status);
    }

}
