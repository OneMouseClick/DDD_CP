package miit.cp.fastfoodnetwork.purchasing.domain.event;

import java.time.Instant;
import java.util.UUID;

public record SupplyOrderCreated(UUID aggregateId, UUID supplierId, Instant occurredAt)
        implements PurchasingEvent {
}
