package miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.domain.BatchStatus;

public record StockBatchResponse(
        UUID id,
        UUID productId,
        UUID receptionId,
        String sourceKey,
        LocalDate expiryDate,
        BigDecimal quantity,
        Instant receivedAt,
        BatchStatus status) {
}
