package miit.cp.fastfoodnetwork.inventory.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CriticalStockLevelReached(
        UUID aggregateId,
        UUID productId,
        BigDecimal availableQuantity,
        BigDecimal threshold,
        Instant occurredAt) implements InventoryEvent {
}
