package miit.cp.fastfoodnetwork.purchasing.domain.event;

import java.time.Instant;
import java.util.UUID;

public record ProductsReturned(UUID aggregateId, Instant occurredAt) implements PurchasingEvent {
}
