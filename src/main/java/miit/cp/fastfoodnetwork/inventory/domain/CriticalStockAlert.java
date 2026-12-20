package miit.cp.fastfoodnetwork.inventory.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CriticalStockAlert(
        UUID id,
        UUID productId,
        BigDecimal availableQuantity,
        BigDecimal threshold,
        Instant occurredAt) {
}
