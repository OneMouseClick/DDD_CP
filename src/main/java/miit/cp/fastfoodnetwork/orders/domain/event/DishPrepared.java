package miit.cp.fastfoodnetwork.orders.domain.event;

import java.time.Instant;
import java.util.UUID;

public record DishPrepared(UUID aggregateId, UUID itemId, boolean orderReady, Instant occurredAt)
        implements OrderEvent {
}
