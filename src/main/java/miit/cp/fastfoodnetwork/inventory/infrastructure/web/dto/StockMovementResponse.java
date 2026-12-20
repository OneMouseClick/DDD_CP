package miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.domain.MovementType;

public record StockMovementResponse(
        UUID id,
        UUID productId,
        UUID batchId,
        MovementType type,
        BigDecimal quantity,
        String reference,
        Instant occurredAt) {
}
