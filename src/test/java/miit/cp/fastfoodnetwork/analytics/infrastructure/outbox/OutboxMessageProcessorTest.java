package miit.cp.fastfoodnetwork.analytics.infrastructure.outbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.analytics.application.port.out.CompletedOrdersProjectionPort;
import miit.cp.fastfoodnetwork.analytics.application.port.out.EventOutboxPort;
import miit.cp.fastfoodnetwork.analytics.infrastructure.clickhouse.ClickHouseAdapterConfiguration;
import org.junit.jupiter.api.Test;

class OutboxMessageProcessorTest {

    private static final UUID EVENT_ID = UUID.randomUUID();
    private static final UUID ORDER_ID = UUID.randomUUID();

    @Test
    void successfulDeliveryMarksMessageProcessed() {
        InMemoryEventOutbox repository = new InMemoryEventOutbox(message());
        RecordingProjection projection = new RecordingProjection();
        OutboxMessageProcessor processor = new OutboxMessageProcessor(
                repository, projection, noSchemaConfiguration());

        processor.process(EVENT_ID);

        assertEquals(1, projection.calls);
        assertTrue(repository.processed);
    }

    @Test
    void failedDeliverySchedulesRetryAndKeepsPending() {
        InMemoryEventOutbox repository = new InMemoryEventOutbox(message());
        RecordingProjection projection = new RecordingProjection();
        projection.failure = new IllegalStateException("ClickHouse unavailable");
        OutboxMessageProcessor processor = new OutboxMessageProcessor(
                repository, projection, noSchemaConfiguration());

        processor.process(EVENT_ID);

        assertEquals(1, repository.attempts);
        assertTrue(repository.nextAttemptAt.isAfter(Instant.now()));
        assertNotNull(repository.lastError);
        assertEquals(false, repository.processed);
    }

    @Test
    void failedDeliveryRecoversOnSubsequentAttempt() {
        InMemoryEventOutbox repository = new InMemoryEventOutbox(message());
        RecordingProjection projection = new RecordingProjection();
        projection.failure = new IllegalStateException("ClickHouse unavailable");
        OutboxMessageProcessor processor = new OutboxMessageProcessor(
                repository, projection, noSchemaConfiguration());

        processor.process(EVENT_ID);

        assertFalse(repository.processed);
        assertEquals(1, repository.attempts);
        assertNotNull(repository.lastError);

        projection.failure = null;
        processor.process(EVENT_ID);

        assertTrue(repository.processed);
        assertEquals(2, projection.calls);
        assertEquals(1, repository.attempts);
    }

    private EventOutboxPort.OutboxEvent message() {
        return new EventOutboxPort.OutboxEvent(
                EVENT_ID,
                ORDER_ID,
                new BigDecimal("700.00"),
                Instant.parse("2026-12-20T10:00:00Z"),
                0);
    }

    private ClickHouseAdapterConfiguration noSchemaConfiguration() {
        return new ClickHouseAdapterConfiguration(
                "jdbc:clickhouse://localhost:8123/default",
                "default",
                "",
                false,
                "classpath:db/clickhouse/V1__create_completed_orders.sql",
                new org.springframework.core.io.DefaultResourceLoader());
    }

    private static final class RecordingProjection implements CompletedOrdersProjectionPort {

        private int calls;
        private RuntimeException failure;

        @Override
        public void upsertCompletedOrder(
                UUID eventId, UUID orderId, BigDecimal totalAmount, Instant completedAt) {
            calls++;
            if (failure != null) {
                throw failure;
            }
        }
    }

    private static final class InMemoryEventOutbox implements EventOutboxPort {

        private EventOutboxPort.OutboxEvent message;
        private boolean processed;
        private int attempts;
        private Instant nextAttemptAt;
        private String lastError;

        private InMemoryEventOutbox(EventOutboxPort.OutboxEvent message) {
            this.message = message;
        }

        @Override
        public List<UUID> findDueIds(int limit, Instant now) {
            return List.of(message.id());
        }

        @Override
        public Optional<EventOutboxPort.OutboxEvent> lockById(UUID id) {
            return Optional.of(message);
        }

        @Override
        public void markProcessed(UUID id, Instant now) {
            processed = true;
        }

        @Override
        public void markFailed(
                UUID id, int attempts, Instant nextAttemptAt, String lastError) {
            this.attempts = attempts;
            this.nextAttemptAt = nextAttemptAt;
            this.lastError = lastError;
            this.message = new EventOutboxPort.OutboxEvent(
                    message.id(),
                    message.orderId(),
                    message.totalAmount(),
                    message.occurredAt(),
                    attempts);
        }
    }
}
