package miit.cp.fastfoodnetwork.inventory.infrastructure.repository;

import java.util.List;
import miit.cp.fastfoodnetwork.inventory.application.port.out.CriticalStockAlertRepository;
import miit.cp.fastfoodnetwork.inventory.domain.CriticalStockAlert;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class CriticalStockAlertRepositoryAdapter implements CriticalStockAlertRepository {

    private final CriticalStockAlertJpaRepository repository;

    public CriticalStockAlertRepositoryAdapter(CriticalStockAlertJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(CriticalStockAlert alert) {
        repository.save(CriticalStockAlertJpaEntity.fromDomain(alert));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CriticalStockAlert> findAll() {
        return repository.findAllByOrderByOccurredAtDesc().stream()
                .map(CriticalStockAlertJpaEntity::toDomain)
                .toList();
    }
}
