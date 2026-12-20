package miit.cp.fastfoodnetwork.orders.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CustomerOrderPlaced(
        UUID aggregateId, BigDecimal totalAmount, Instant occurredAt) implements OrderEvent {
}
