package miit.cp.fastfoodnetwork.inventory.application.command;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record TakeInventoryCommand(UUID productId, Map<UUID, BigDecimal> countedQuantities) {
}
