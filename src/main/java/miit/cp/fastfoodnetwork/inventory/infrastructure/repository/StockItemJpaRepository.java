package miit.cp.fastfoodnetwork.inventory.infrastructure.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockItemJpaRepository extends JpaRepository<StockItemJpaEntity, UUID> {
}
