package miit.cp.fastfoodnetwork.purchasing.domain.event;

import java.time.Instant;
import java.util.UUID;

public record ProductsChecked(UUID aggregateId, boolean passed, Instant occurredAt)
        implements PurchasingEvent {
}
