package miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.domain.InventoryCountStatus;

public record InventoryCountResponse(
        UUID id,
        UUID productId,
        long stockVersion,
        InventoryCountStatus status,
        Instant takenAt,
        Instant adjustedAt,
        List<InventoryCountLineResponse> lines) {
}
