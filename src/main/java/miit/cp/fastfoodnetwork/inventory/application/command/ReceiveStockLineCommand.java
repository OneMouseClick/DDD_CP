package miit.cp.fastfoodnetwork.inventory.application.command;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ReceiveStockLineCommand(
        UUID productId,
        String productName,
        String unit,
        BigDecimal quantity,
        LocalDate expiryDate,
        java.math.BigDecimal criticalThreshold,
        String sourceKey) {
}
