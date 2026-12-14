package dev.kayquemiguel.aegis.security.infrastructure;

import dev.kayquemiguel.aegis.security.application.AdminTransactionPort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

@Component
public final class SpringAdminTransactionAdapter
        implements AdminTransactionPort {

    private final TransactionTemplate required;
    private final TransactionTemplate readOnly;
    private final TransactionTemplate mandatory;

    public SpringAdminTransactionAdapter(
            PlatformTransactionManager manager
    ) {
        required = new TransactionTemplate(manager);
        required.setPropagationBehavior(
                TransactionDefinition.PROPAGATION_REQUIRED
        );

        readOnly = new TransactionTemplate(manager);
        readOnly.setPropagationBehavior(
                TransactionDefinition.PROPAGATION_REQUIRED
        );
        readOnly.setReadOnly(true);

        mandatory = new TransactionTemplate(manager);
        mandatory.setPropagationBehavior(
                TransactionDefinition.PROPAGATION_MANDATORY
        );
    }

    @Override
    public <T> T required(Supplier<T> operation) {
        return required.execute(
                status -> operation.get()
        );
    }

    @Override
    public void required(Runnable operation) {
        required.executeWithoutResult(
                status -> operation.run()
        );
    }

    @Override
    public void mandatory(Runnable operation) {
        mandatory.executeWithoutResult(
                status -> operation.run()
        );
    }

    @Override
    public <T> T readOnly(Supplier<T> operation) {
        return readOnly.execute(
                status -> operation.get()
        );
    }
}
