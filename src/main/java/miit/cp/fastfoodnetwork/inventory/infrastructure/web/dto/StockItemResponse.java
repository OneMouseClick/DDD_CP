package miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record StockItemResponse(
        UUID productId,
        String productName,
        String unit,
        BigDecimal criticalThreshold,
        BigDecimal availableQuantity,
        long version,
        List<StockBatchResponse> batches) {
}
