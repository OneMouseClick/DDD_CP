package miit.cp.fastfoodnetwork.orders.infrastructure.outbox;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderOutboxJpaRepository extends JpaRepository<OrderOutboxJpaEntity, UUID> {
}
