package miit.cp.fastfoodnetwork.inventory.infrastructure.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.application.port.out.StockItemRepository;
import miit.cp.fastfoodnetwork.inventory.domain.Quantity;
import miit.cp.fastfoodnetwork.inventory.domain.StockItem;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class StockItemRepositoryAdapter implements StockItemRepository {

    private final StockItemJpaRepository repository;

    public StockItemRepositoryAdapter(StockItemJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StockItem> findById(UUID productId) {
        return repository.findById(productId).map(StockItemRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockItem> findAll() {
        return repository.findAll().stream()
                .map(StockItemRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    public void save(StockItem stockItem) {
        StockItemJpaEntity entity = repository.findById(stockItem.getProductId()).orElse(null);
        if (entity == null) {
            repository.save(StockItemJpaEntity.fromDomain(stockItem));
        } else {
            entity.updateFromDomain(stockItem);
        }
    }

    private static StockItem toDomain(StockItemJpaEntity entity) {
        return new StockItem(
                entity.getProductId(),
                entity.getProductName(),
                entity.getUnit(),
                Quantity.of(entity.getCriticalThreshold()),
                entity.getBatches().stream()
                        .map(batch -> batch.toDomain(entity.getProductId()))
                        .toList(),
                entity.getVersionValue());
    }
}
