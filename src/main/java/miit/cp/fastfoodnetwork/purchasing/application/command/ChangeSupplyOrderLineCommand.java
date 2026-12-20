package miit.cp.fastfoodnetwork.purchasing.application.command;

import java.math.BigDecimal;
import java.util.UUID;

public record ChangeSupplyOrderLineCommand(
        UUID supplyOrderId, UUID lineId, BigDecimal quantity) {
}
