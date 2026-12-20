package miit.cp.fastfoodnetwork.purchasing.application.command;

import java.math.BigDecimal;
import java.util.UUID;

public record AddSupplyOrderLineCommand(UUID supplyOrderId, UUID productId, BigDecimal quantity) {
}
