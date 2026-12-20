package miit.cp.fastfoodnetwork.orders.infrastructure.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import miit.cp.fastfoodnetwork.orders.domain.Money;
import miit.cp.fastfoodnetwork.orders.domain.OrderItem;

@Entity
@Table(name = "orders_order_item")
public class OrderItemJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private CustomerOrderJpaEntity order;

    @Column(name = "dish_id", nullable = false)
    private UUID dishId;

    @Column(name = "dish_name", nullable = false)
    private String dishName;

    @Column(name = "unit_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private boolean prepared;

    @Column(name = "prepared_at")
    private Instant preparedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected OrderItemJpaEntity() {
    }

    void setOrder(CustomerOrderJpaEntity order) {
        this.order = order;
    }

    void updateFromDomain(OrderItem item) {
        id = item.getId();
        dishId = item.getDishId();
        dishName = item.getDishName();
        unitPrice = item.getUnitPrice().amount();
        quantity = item.getQuantity();
        prepared = item.isPrepared();
        preparedAt = item.getPreparedAt();
        createdAt = item.getCreatedAt();
    }

    OrderItem toDomain() {
        return new OrderItem(
                id,
                dishId,
                dishName,
                Money.of(unitPrice),
                quantity,
                prepared,
                preparedAt,
                createdAt);
    }

    UUID getId() {
        return id;
    }
}
