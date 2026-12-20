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
import miit.cp.fastfoodnetwork.purchasing.domain.Quantity;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrderLine;

@Entity
@Table(name = "purchasing_supply_order_line")
public class SupplyOrderLineJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supply_order_id", nullable = false)
    private SupplyOrderJpaEntity supplyOrder;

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

    protected SupplyOrderLineJpaEntity() {
    }

    void setSupplyOrder(SupplyOrderJpaEntity supplyOrder) {
        this.supplyOrder = supplyOrder;
    }

    void updateFromDomain(SupplyOrderLine line) {
        id = line.getId();
        productId = line.getProductId();
        productName = line.getProductName();
        unit = line.getUnit();
        quantity = line.getQuantity().value();
        createdAt = line.getCreatedAt();
    }

    SupplyOrderLine toDomain() {
        return new SupplyOrderLine(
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
