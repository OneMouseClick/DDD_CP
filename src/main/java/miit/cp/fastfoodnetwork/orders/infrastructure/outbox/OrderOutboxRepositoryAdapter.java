package miit.cp.fastfoodnetwork.orders.infrastructure.outbox;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import miit.cp.fastfoodnetwork.orders.application.port.out.OrderOutboxPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class OrderOutboxRepositoryAdapter implements OrderOutboxPort {

    private final OrderOutboxJpaRepository repository;

    public OrderOutboxRepositoryAdapter(OrderOutboxJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void appendCustomerOrderCompleted(
            UUID eventId, UUID orderId, BigDecimal totalAmount, Instant occurredAt) {
        repository.save(OrderOutboxJpaEntity.create(
                eventId, orderId, totalAmount, occurredAt));
    }
}
