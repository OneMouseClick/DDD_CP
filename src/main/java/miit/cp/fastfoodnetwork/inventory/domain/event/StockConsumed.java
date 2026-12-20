package miit.cp.fastfoodnetwork.inventory.domain.event;

import java.time.Instant;
import java.util.UUID;

public record StockConsumed(UUID aggregateId, Instant occurredAt) implements InventoryEvent {
}
