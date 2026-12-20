package miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record InventoryCountLineResponse(UUID batchId, BigDecimal countedQuantity) {
}
