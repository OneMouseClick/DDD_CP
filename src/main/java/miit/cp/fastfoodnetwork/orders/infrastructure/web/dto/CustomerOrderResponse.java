package miit.cp.fastfoodnetwork.orders.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.orders.domain.OrderStatus;

public record CustomerOrderResponse(
        UUID id,
        OrderStatus status,
        BigDecimal totalAmount,
        Instant createdAt,
        Instant placedAt,
        Instant cookingStartedAt,
        Instant readyAt,
        Instant completedAt,
        Instant cancelledAt,
        List<OrderItemResponse> items) {
}
