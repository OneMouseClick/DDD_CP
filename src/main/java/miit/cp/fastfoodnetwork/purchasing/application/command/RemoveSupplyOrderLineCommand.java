package miit.cp.fastfoodnetwork.purchasing.application.command;

import java.util.UUID;

public record RemoveSupplyOrderLineCommand(UUID supplyOrderId, UUID lineId) {
}
