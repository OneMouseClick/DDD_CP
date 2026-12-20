package miit.cp.fastfoodnetwork.inventory.application.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.domain.StockBatch;

public record StockItemView(
        UUID productId,
        String productName,
        String unit,
        BigDecimal criticalThreshold,
        BigDecimal availableQuantity,
        long version,
        List<StockBatch> batches) {
}
