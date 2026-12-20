package miit.cp.fastfoodnetwork.purchasing.domain.event;

import java.time.Instant;
import java.util.UUID;

public record DeliveryExpected(UUID aggregateId, UUID supplyOrderId, Instant occurredAt)
        implements PurchasingEvent {
}
