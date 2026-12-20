package miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrderStatus;

public record SupplyOrderResponse(
        UUID id,
        UUID supplierId,
        String supplierName,
        SupplyOrderStatus status,
        String supplierResponseComment,
        Instant createdAt,
        Instant sentAt,
        Instant respondedAt,
        List<SupplyOrderLineResponse> lines) {
}
