package miit.cp.fastfoodnetwork.orders.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CustomerOrderCompleted(
        UUID aggregateId,
        UUID orderId,
        BigDecimal totalAmount,
        Instant completedAt) implements OrderEvent {

    @Override
    public Instant occurredAt() {
        return completedAt;
    }
}
