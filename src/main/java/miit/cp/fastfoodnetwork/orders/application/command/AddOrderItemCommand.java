package miit.cp.fastfoodnetwork.orders.application.command;

import java.util.UUID;

public record AddOrderItemCommand(UUID orderId, UUID dishId, int quantity) {
}
