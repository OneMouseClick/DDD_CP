package miit.cp.fastfoodnetwork.orders.infrastructure.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.orders.application.port.out.CustomerOrderRepository;
import miit.cp.fastfoodnetwork.orders.domain.CustomerOrder;
import miit.cp.fastfoodnetwork.orders.domain.Money;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class CustomerOrderRepositoryAdapter implements CustomerOrderRepository {

    private final CustomerOrderJpaRepository repository;

    public CustomerOrderRepositoryAdapter(CustomerOrderJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CustomerOrder> findById(UUID id) {
        return repository.findById(id).map(CustomerOrderRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerOrder> findAll() {
        return repository.findAll().stream()
                .map(CustomerOrderRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    public void save(CustomerOrder order) {
        CustomerOrderJpaEntity entity = repository.findById(order.getId()).orElse(null);
        if (entity == null) {
            repository.save(CustomerOrderJpaEntity.fromDomain(order));
        } else {
            entity.markPersisted();
            entity.updateFromDomain(order);
        }
    }

    private static CustomerOrder toDomain(CustomerOrderJpaEntity entity) {
        return new CustomerOrder(
                entity.getId(),
                entity.getItems().stream().map(OrderItemJpaEntity::toDomain).toList(),
                entity.getStatus(),
                Money.of(entity.getTotalAmount()),
                entity.getCreatedAt(),
                entity.getPlacedAt(),
                entity.getCookingStartedAt(),
                entity.getReadyAt(),
                entity.getCompletedAt(),
                entity.getCancelledAt());
    }
}
