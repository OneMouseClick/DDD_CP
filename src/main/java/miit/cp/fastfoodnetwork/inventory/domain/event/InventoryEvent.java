package miit.cp.fastfoodnetwork.inventory.domain.event;

import java.time.Instant;
import java.util.UUID;

public sealed interface InventoryEvent
        permits StockReceived, StockConsumed, ProductsWrittenOff, InventoryTaken,
        InventoryAdjusted, CriticalStockLevelReached {

    UUID aggregateId();

    Instant occurredAt();
}
