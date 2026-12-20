package miit.cp.fastfoodnetwork.purchasing.infrastructure.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryJpaRepository extends JpaRepository<DeliveryJpaEntity, UUID> {

    Optional<DeliveryJpaEntity> findBySupplyOrderId(UUID supplyOrderId);
}
