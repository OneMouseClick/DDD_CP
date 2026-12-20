package miit.cp.fastfoodnetwork.inventory.domain;

import java.time.Instant;
import java.util.UUID;

public record StockMovement(
        UUID id,
        UUID productId,
        UUID batchId,
        MovementType type,
        Quantity quantity,
        String reference,
        Instant occurredAt) {
}
