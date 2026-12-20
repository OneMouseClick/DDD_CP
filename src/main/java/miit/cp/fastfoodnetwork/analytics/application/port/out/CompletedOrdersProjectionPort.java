package miit.cp.fastfoodnetwork.analytics.application.port.out;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public interface CompletedOrdersProjectionPort {

    void upsertCompletedOrder(
            UUID eventId,
            UUID orderId,
            BigDecimal totalAmount,
            Instant completedAt);
}
