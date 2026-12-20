package miit.cp.fastfoodnetwork.orders.application.command;

import java.util.UUID;

public record RemoveOrderItemCommand(UUID orderId, UUID itemId) {
}
