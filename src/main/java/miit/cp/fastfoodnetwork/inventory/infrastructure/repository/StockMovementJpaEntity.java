package miit.cp.fastfoodnetwork.inventory.infrastructure.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.domain.MovementType;
import miit.cp.fastfoodnetwork.inventory.domain.Quantity;
import miit.cp.fastfoodnetwork.inventory.domain.StockMovement;

@Entity
@Table(name = "inventory_stock_movement")
public class StockMovementJpaEntity {

    @Id
    private UUID id;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "batch_id")
    private UUID batchId;

    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false)
    private MovementType type;

    @Column(nullable = false, precision = 19, scale = 3)
    private BigDecimal quantity;

    @Column(nullable = false, length = 255)
    private String reference;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected StockMovementJpaEntity() {
    }

    static StockMovementJpaEntity fromDomain(StockMovement movement) {
        StockMovementJpaEntity entity = new StockMovementJpaEntity();
        entity.id = movement.id();
        entity.productId = movement.productId();
        entity.batchId = movement.batchId();
        entity.type = movement.type();
        entity.quantity = movement.quantity().value();
        entity.reference = movement.reference();
        entity.occurredAt = movement.occurredAt();
        return entity;
    }

    StockMovement toDomain() {
        return new StockMovement(
                id, productId, batchId, type, Quantity.of(quantity), reference, occurredAt);
    }
}
