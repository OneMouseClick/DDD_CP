package miit.cp.fastfoodnetwork.purchasing.domain.event;

import java.time.Instant;
import java.util.UUID;

public record ProductsRejected(UUID aggregateId, String reason, Instant occurredAt)
        implements PurchasingEvent {
}
