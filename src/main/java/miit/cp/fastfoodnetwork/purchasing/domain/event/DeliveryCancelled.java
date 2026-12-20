package miit.cp.fastfoodnetwork.purchasing.domain.event;

import java.time.Instant;
import java.util.UUID;

public record DeliveryCancelled(UUID aggregateId, Instant occurredAt) implements PurchasingEvent {
}
