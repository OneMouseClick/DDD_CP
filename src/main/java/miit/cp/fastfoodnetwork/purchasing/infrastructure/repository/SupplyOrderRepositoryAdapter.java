package miit.cp.fastfoodnetwork.purchasing.infrastructure.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.SupplyOrderRepository;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class SupplyOrderRepositoryAdapter implements SupplyOrderRepository {

    private final SupplyOrderJpaRepository repository;

    public SupplyOrderRepositoryAdapter(SupplyOrderJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SupplyOrder> findById(UUID id) {
        return repository.findById(id).map(SupplyOrderRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplyOrder> findAll() {
        return repository.findAll().stream()
                .map(SupplyOrderRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    public void save(SupplyOrder order) {
        SupplyOrderJpaEntity entity = repository.findById(order.getId()).orElse(null);
        if (entity == null) {
            repository.save(SupplyOrderJpaEntity.fromDomain(order));
        } else {
            entity.updateFromDomain(order);
        }
    }

    private static SupplyOrder toDomain(SupplyOrderJpaEntity entity) {
        return new SupplyOrder(
                entity.getId(),
                entity.getSupplierId(),
                entity.getSupplierName(),
                entity.getLines().stream().map(SupplyOrderLineJpaEntity::toDomain).toList(),
                entity.getStatus(),
                entity.getSupplierResponseComment(),
                entity.getCreatedAt(),
                entity.getSentAt(),
                entity.getRespondedAt());
    }
}
