package miit.cp.fastfoodnetwork.orders.infrastructure.repository;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import miit.cp.fastfoodnetwork.orders.domain.CustomerOrder;
import miit.cp.fastfoodnetwork.orders.domain.Money;
import miit.cp.fastfoodnetwork.orders.domain.OrderItem;
import miit.cp.fastfoodnetwork.orders.domain.OrderStatus;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "orders_customer_order")
public class CustomerOrderJpaEntity implements Persistable<UUID> {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "placed_at")
    private Instant placedAt;

    @Column(name = "cooking_started_at")
    private Instant cookingStartedAt;

    @Column(name = "ready_at")
    private Instant readyAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Version
    @Column(nullable = false)
    private long version;

    @Transient
    private boolean persisted;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true,
            fetch = FetchType.LAZY)
    @OrderBy("createdAt ASC")
    private List<OrderItemJpaEntity> items = new ArrayList<>();

    protected CustomerOrderJpaEntity() {
    }

    static CustomerOrderJpaEntity fromDomain(CustomerOrder order) {
        CustomerOrderJpaEntity entity = new CustomerOrderJpaEntity();
        entity.updateFromDomain(order);
        return entity;
    }

    void markPersisted() {
        persisted = true;
    }

    @Override
    public boolean isNew() {
        return !persisted;
    }

    void updateFromDomain(CustomerOrder order) {
        id = order.getId();
        status = order.getStatus();
        totalAmount = order.getTotalAmount().amount();
        createdAt = order.getCreatedAt();
        placedAt = order.getPlacedAt();
        cookingStartedAt = order.getCookingStartedAt();
        readyAt = order.getReadyAt();
        completedAt = order.getCompletedAt();
        cancelledAt = order.getCancelledAt();
        replaceItems(order);
    }

    private void replaceItems(CustomerOrder order) {
        var existing = new HashMap<UUID, OrderItemJpaEntity>();
        for (OrderItemJpaEntity item : items) {
            existing.put(item.getId(), item);
        }
        var domainIds = order.getItems().stream()
                .map(OrderItem::getId)
                .collect(Collectors.toSet());
        items.removeIf(item -> !domainIds.contains(item.getId()));
        for (OrderItem domainItem : order.getItems()) {
            OrderItemJpaEntity entity = existing.get(domainItem.getId());
            if (entity == null) {
                entity = new OrderItemJpaEntity();
                entity.setOrder(this);
                entity.updateFromDomain(domainItem);
                items.add(entity);
            } else {
                entity.updateFromDomain(domainItem);
            }
        }
    }

    @Override
    public UUID getId() {
        return id;
    }

    OrderStatus getStatus() {
        return status;
    }

    BigDecimal getTotalAmount() {
        return totalAmount;
    }

    Instant getCreatedAt() {
        return createdAt;
    }

    Instant getPlacedAt() {
        return placedAt;
    }

    Instant getCookingStartedAt() {
        return cookingStartedAt;
    }

    Instant getReadyAt() {
        return readyAt;
    }

    Instant getCompletedAt() {
        return completedAt;
    }

    Instant getCancelledAt() {
        return cancelledAt;
    }

    List<OrderItemJpaEntity> getItems() {
        return items;
    }
}
