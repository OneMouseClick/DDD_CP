package miit.cp.fastfoodnetwork.purchasing.infrastructure.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.DeliveryRepository;
import miit.cp.fastfoodnetwork.purchasing.domain.Delivery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class DeliveryRepositoryAdapter implements DeliveryRepository {

    private final DeliveryJpaRepository repository;

    public DeliveryRepositoryAdapter(DeliveryJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Delivery> findById(UUID id) {
        return repository.findById(id).map(DeliveryRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Delivery> findBySupplyOrderId(UUID supplyOrderId) {
        return repository.findBySupplyOrderId(supplyOrderId)
                .map(DeliveryRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Delivery> findAll() {
        return repository.findAll().stream()
                .map(DeliveryRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    public void save(Delivery delivery) {
        DeliveryJpaEntity entity = repository.findById(delivery.getId()).orElse(null);
        if (entity == null) {
            repository.save(DeliveryJpaEntity.fromDomain(delivery));
        } else {
            entity.updateFromDomain(delivery);
        }
    }

    private static Delivery toDomain(DeliveryJpaEntity entity) {
        return new Delivery(
                entity.getId(),
                entity.getSupplyOrderId(),
                entity.getSupplierId(),
                entity.getLines().stream().map(DeliveryLineJpaEntity::toDomain).toList(),
                entity.getStatus(),
                entity.getInspectionResult(),
                entity.getInspectionComment(),
                entity.getRejectionReason(),
                entity.getExternalDispatchReference(),
                entity.getStockReceptionId(),
                entity.getCreatedAt(),
                entity.getDispatchedAt(),
                entity.getArrivedAt(),
                entity.getCheckedAt(),
                entity.getAcceptedAt(),
                entity.getRejectedAt(),
                entity.getReturnRequestedAt(),
                entity.getReturnedAt(),
                entity.getCancelledAt());
    }
}
