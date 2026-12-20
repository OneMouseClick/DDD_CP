package miit.cp.fastfoodnetwork.inventory.infrastructure.repository;

import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.application.port.out.StockMovementRepository;
import miit.cp.fastfoodnetwork.inventory.domain.StockMovement;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class StockMovementRepositoryAdapter implements StockMovementRepository {

    private final StockMovementJpaRepository repository;

    public StockMovementRepositoryAdapter(StockMovementJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(StockMovement movement) {
        repository.save(StockMovementJpaEntity.fromDomain(movement));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMovement> findByProductId(UUID productId) {
        return repository.findByProductIdOrderByOccurredAtAsc(productId).stream()
                .map(StockMovementJpaEntity::toDomain)
                .toList();
    }
}
