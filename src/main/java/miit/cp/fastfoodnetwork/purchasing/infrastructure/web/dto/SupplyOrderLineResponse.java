package miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SupplyOrderLineResponse(
        UUID id,
        UUID productId,
        String productName,
        String unit,
        BigDecimal quantity,
        Instant createdAt) {
}
