package miit.cp.fastfoodnetwork.purchasing.domain;

import java.time.Instant;
import java.util.UUID;

public record DeliveryLine(
        UUID id,
        UUID productId,
        String productName,
        String unit,
        Quantity quantity,
        Instant createdAt) {
}
