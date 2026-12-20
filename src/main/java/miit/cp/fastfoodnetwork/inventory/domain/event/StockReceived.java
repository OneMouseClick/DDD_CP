package miit.cp.fastfoodnetwork.inventory.domain.event;

import java.time.Instant;
import java.util.UUID;

public record StockReceived(
        UUID aggregateId, UUID receptionId, UUID batchId, Instant occurredAt)
        implements InventoryEvent {
}
