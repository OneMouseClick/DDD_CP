package miit.cp.fastfoodnetwork.orders.application.port.out;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public interface OrderOutboxPort {

    void appendCustomerOrderCompleted(
            UUID eventId, UUID orderId, BigDecimal totalAmount, Instant occurredAt);
}
