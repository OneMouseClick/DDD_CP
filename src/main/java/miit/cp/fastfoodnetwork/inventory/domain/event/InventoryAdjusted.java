package miit.cp.fastfoodnetwork.inventory.domain.event;

import java.time.Instant;
import java.util.UUID;

public record InventoryAdjusted(UUID aggregateId, UUID inventoryCountId, Instant occurredAt)
        implements InventoryEvent {
}
