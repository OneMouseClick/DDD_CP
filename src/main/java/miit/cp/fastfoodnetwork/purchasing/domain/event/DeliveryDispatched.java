package miit.cp.fastfoodnetwork.purchasing.domain.event;

import java.time.Instant;
import java.util.UUID;

public record DeliveryDispatched(UUID aggregateId, Instant occurredAt) implements PurchasingEvent {
}
