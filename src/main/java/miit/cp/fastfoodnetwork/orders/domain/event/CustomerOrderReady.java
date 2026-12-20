package miit.cp.fastfoodnetwork.orders.domain.event;

import java.time.Instant;
import java.util.UUID;

public record CustomerOrderReady(UUID aggregateId, Instant occurredAt) implements OrderEvent {
}
