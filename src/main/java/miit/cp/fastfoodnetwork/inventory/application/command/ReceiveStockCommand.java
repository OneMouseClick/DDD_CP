package miit.cp.fastfoodnetwork.inventory.application.command;

import java.util.List;
import java.util.UUID;

public record ReceiveStockCommand(
        UUID receptionId,
        UUID deliveryId,
        List<ReceiveStockLineCommand> lines) {
}
