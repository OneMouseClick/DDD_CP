package miit.cp.fastfoodnetwork.orders.domain.event;

import java.time.Instant;
import java.util.UUID;

public record CustomerOrderCreated(UUID aggregateId, Instant occurredAt) implements OrderEvent {
}
