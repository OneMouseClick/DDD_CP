package miit.cp.fastfoodnetwork.orders.infrastructure.outbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "orders_outbox")
public class OrderOutboxJpaEntity {

    @Id
    private UUID id;

    @Column(name = "aggregate_id", nullable = false)
    private UUID aggregateId;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "processed_at")
    private Instant processedAt;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @Column(name = "last_error")
    private String lastError;

    protected OrderOutboxJpaEntity() {
    }

    static OrderOutboxJpaEntity create(
            UUID eventId, UUID orderId, BigDecimal totalAmount, Instant occurredAt) {
        OrderOutboxJpaEntity entity = new OrderOutboxJpaEntity();
        entity.id = eventId;
        entity.aggregateId = orderId;
        entity.eventType = "CustomerOrderCompleted";
        entity.orderId = orderId;
        entity.totalAmount = totalAmount;
        entity.occurredAt = occurredAt;
        entity.createdAt = occurredAt;
        entity.attempts = 0;
        entity.nextAttemptAt = occurredAt;
        return entity;
    }
}
