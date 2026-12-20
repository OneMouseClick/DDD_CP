package miit.cp.fastfoodnetwork.orders.application.command;

import java.util.UUID;

public record ChangeOrderItemCommand(UUID orderId, UUID itemId, int quantity) {
}
