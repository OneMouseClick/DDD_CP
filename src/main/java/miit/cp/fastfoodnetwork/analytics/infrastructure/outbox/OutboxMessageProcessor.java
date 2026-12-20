package miit.cp.fastfoodnetwork.analytics.infrastructure.outbox;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import miit.cp.fastfoodnetwork.analytics.application.port.out.CompletedOrdersProjectionPort;
import miit.cp.fastfoodnetwork.analytics.application.port.out.EventOutboxPort;
import miit.cp.fastfoodnetwork.analytics.application.port.out.EventOutboxPort.OutboxEvent;
import miit.cp.fastfoodnetwork.analytics.infrastructure.clickhouse.ClickHouseAdapterConfiguration;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxMessageProcessor {

    private static final int MAX_ERROR_LENGTH = 1000;

    private final EventOutboxPort repository;
    private final CompletedOrdersProjectionPort projectionPort;
    private final ClickHouseAdapterConfiguration clickHouseConfiguration;

    public OutboxMessageProcessor(
            EventOutboxPort repository,
            CompletedOrdersProjectionPort projectionPort,
            ClickHouseAdapterConfiguration clickHouseConfiguration) {
        this.repository = repository;
        this.projectionPort = projectionPort;
        this.clickHouseConfiguration = clickHouseConfiguration;
    }

    @Transactional
    public void process(UUID messageId) {
        repository.lockById(messageId).ifPresent(message -> deliver(message));
    }

    private void deliver(OutboxEvent message) {
        Instant now = Instant.now();
        try {
            clickHouseConfiguration.ensureSchema();
            projectionPort.upsertCompletedOrder(
                    message.id(), message.orderId(), message.totalAmount(), message.occurredAt());
            repository.markProcessed(message.id(), now);
        } catch (RuntimeException exception) {
            int attempts = message.attempts() + 1;
            Duration backoff = Duration.ofSeconds(Math.min(60, 1L << Math.min(attempts, 6)));
            String error = exception.getMessage() == null
                    ? exception.getClass().getSimpleName()
                    : exception.getMessage();
            repository.markFailed(
                    message.id(),
                    attempts,
                    now.plus(backoff),
                    error.length() > MAX_ERROR_LENGTH ? error.substring(0, MAX_ERROR_LENGTH) : error);
        }
    }
}
