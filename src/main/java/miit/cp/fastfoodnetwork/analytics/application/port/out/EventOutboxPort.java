package miit.cp.fastfoodnetwork.analytics.application.port.out;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventOutboxPort {

    List<UUID> findDueIds(int limit, Instant now);

    Optional<OutboxEvent> lockById(UUID id);

    void markProcessed(UUID id, Instant now);

    void markFailed(UUID id, int attempts, Instant nextAttemptAt, String lastError);

    record OutboxEvent(
            UUID id,
            UUID orderId,
            BigDecimal totalAmount,
            Instant occurredAt,
            int attempts) {
    }
}
