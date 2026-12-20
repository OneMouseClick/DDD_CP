package miit.cp.fastfoodnetwork.purchasing.infrastructure.repository;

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
import miit.cp.fastfoodnetwork.purchasing.domain.DeliveryLine;
import miit.cp.fastfoodnetwork.purchasing.domain.Quantity;

@Entity
@Table(name = "purchasing_delivery_line")
public class DeliveryLineJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_id", nullable = false)
    private DeliveryJpaEntity delivery;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(nullable = false)
    private String unit;

    @Column(nullable = false, precision = 19, scale = 3)
    private BigDecimal quantity;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected DeliveryLineJpaEntity() {
    }

    void setDelivery(DeliveryJpaEntity delivery) {
        this.delivery = delivery;
    }

    void updateFromDomain(DeliveryLine line) {
        id = line.id();
        productId = line.productId();
        productName = line.productName();
        unit = line.unit();
        quantity = line.quantity().value();
        createdAt = line.createdAt();
    }

    DeliveryLine toDomain() {
        return new DeliveryLine(
                id, productId, productName, unit, Quantity.of(quantity), createdAt);
    }

    UUID getId() {
        return id;
    }

    UUID getProductId() {
        return productId;
    }

    String getProductName() {
        return productName;
    }

    String getUnit() {
        return unit;
    }

    BigDecimal getQuantity() {
        return quantity;
    }

    Instant getCreatedAt() {
        return createdAt;
    }
}
