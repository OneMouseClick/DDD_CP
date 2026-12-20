package miit.cp.fastfoodnetwork.orders.domain.event;

import java.time.Instant;
import java.util.UUID;

public record CookingStarted(UUID aggregateId, Instant occurredAt) implements OrderEvent {
}
