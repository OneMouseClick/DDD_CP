package miit.cp.fastfoodnetwork.purchasing.domain.event;

import java.time.Instant;
import java.util.UUID;

public record SupplyOrderConfirmed(UUID aggregateId, String comment, Instant occurredAt)
        implements PurchasingEvent {
}
