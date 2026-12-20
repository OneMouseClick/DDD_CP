package miit.cp.fastfoodnetwork.inventory.infrastructure.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.application.port.out.InventoryCountRepository;
import miit.cp.fastfoodnetwork.inventory.domain.InventoryCount;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class InventoryCountRepositoryAdapter implements InventoryCountRepository {

    private final InventoryCountJpaRepository repository;

    public InventoryCountRepositoryAdapter(InventoryCountJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<InventoryCount> findById(UUID id) {
        return repository.findById(id).map(InventoryCountRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryCount> findByProductId(UUID productId) {
        return repository.findByProductIdOrderByTakenAtDesc(productId).stream()
                .map(InventoryCountRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryCount> findAll() {
        return repository.findAll().stream()
                .map(InventoryCountRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    public void save(InventoryCount inventoryCount) {
        InventoryCountJpaEntity entity = repository.findById(inventoryCount.getId()).orElse(null);
        if (entity == null) {
            repository.save(InventoryCountJpaEntity.fromDomain(inventoryCount));
        } else {
            entity.updateFromDomain(inventoryCount);
        }
    }

    private static InventoryCount toDomain(InventoryCountJpaEntity entity) {
        return new InventoryCount(
                entity.getId(),
                entity.getProductId(),
                entity.getStockVersion(),
                entity.getLines().stream()
                        .map(InventoryCountLineJpaEntity::toDomain)
                        .toList(),
                entity.getTakenAt(),
                entity.getStatus(),
                entity.getAdjustedAt());
    }
}
