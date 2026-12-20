package miit.cp.fastfoodnetwork.orders.infrastructure.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerOrderJpaRepository extends JpaRepository<CustomerOrderJpaEntity, UUID> {
}
