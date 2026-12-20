package miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CriticalStockAlertResponse(
        UUID id,
        UUID productId,
        BigDecimal availableQuantity,
        BigDecimal threshold,
        Instant occurredAt) {
}
