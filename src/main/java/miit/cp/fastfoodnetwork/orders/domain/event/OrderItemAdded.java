package miit.cp.fastfoodnetwork.orders.domain.event;

import java.time.Instant;
import java.util.UUID;

public record OrderItemAdded(UUID aggregateId, UUID itemId, Instant occurredAt)
        implements OrderEvent {
}
