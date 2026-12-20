package miit.cp.fastfoodnetwork.inventory.infrastructure.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CriticalStockAlertJpaRepository
        extends JpaRepository<CriticalStockAlertJpaEntity, UUID> {

    List<CriticalStockAlertJpaEntity> findAllByOrderByOccurredAtDesc();
}
