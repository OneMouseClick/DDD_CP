package miit.cp.fastfoodnetwork.purchasing.domain.event;

import java.time.Instant;
import java.util.UUID;

public record ProductsAccepted(UUID aggregateId, UUID stockReceptionId, Instant occurredAt)
        implements PurchasingEvent {
}
