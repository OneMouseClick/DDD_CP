package miit.cp.fastfoodnetwork.inventory.domain.event;

import java.time.Instant;
import java.util.UUID;

public record ProductsWrittenOff(UUID aggregateId, Instant occurredAt)
        implements InventoryEvent {
}
