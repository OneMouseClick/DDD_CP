package miit.cp.fastfoodnetwork.purchasing.application.port.out;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface StockReceptionPort {

    UUID receive(StockReceptionRequest request);

    record StockReceptionRequest(
            UUID receptionId,
            UUID deliveryId,
            UUID supplierId,
            List<Line> lines) {
    }

    record Line(
            String idempotencyKey,
            UUID productId,
            String productName,
            String unit,
            BigDecimal quantity,
            LocalDate expiryDate) {
    }
}
