package miit.cp.fastfoodnetwork.purchasing.infrastructure.repository;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplyOrderJpaRepository extends JpaRepository<SupplyOrderJpaEntity, UUID> {
}
