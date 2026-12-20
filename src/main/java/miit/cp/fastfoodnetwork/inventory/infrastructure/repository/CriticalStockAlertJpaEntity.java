package miit.cp.fastfoodnetwork.inventory.infrastructure.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.domain.CriticalStockAlert;

@Entity
@Table(name = "inventory_critical_alert")
public class CriticalStockAlertJpaEntity {

    @Id
    private UUID id;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "available_quantity", nullable = false, precision = 19, scale = 3)
    private BigDecimal availableQuantity;

    @Column(nullable = false, precision = 19, scale = 3)
    private BigDecimal threshold;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected CriticalStockAlertJpaEntity() {
    }

    static CriticalStockAlertJpaEntity fromDomain(CriticalStockAlert alert) {
        CriticalStockAlertJpaEntity entity = new CriticalStockAlertJpaEntity();
        entity.id = alert.id();
        entity.productId = alert.productId();
        entity.availableQuantity = alert.availableQuantity();
        entity.threshold = alert.threshold();
        entity.occurredAt = alert.occurredAt();
        return entity;
    }

    CriticalStockAlert toDomain() {
        return new CriticalStockAlert(
                id, productId, availableQuantity, threshold, occurredAt);
    }
}
