package miit.cp.fastfoodnetwork.orders.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderItemResponse(
        UUID id,
        UUID dishId,
        String dishName,
        BigDecimal unitPrice,
        int quantity,
        boolean prepared,
        Instant preparedAt,
        Instant createdAt) {
}
