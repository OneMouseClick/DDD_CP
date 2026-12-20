package miit.cp.fastfoodnetwork.inventory.infrastructure.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.domain.InventoryCountLine;
import miit.cp.fastfoodnetwork.inventory.domain.Quantity;

@Entity
@Table(name = "inventory_inventory_count_line")
public class InventoryCountLineJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inventory_count_id", nullable = false)
    private InventoryCountJpaEntity inventoryCount;

    @Column(name = "batch_id", nullable = false)
    private UUID batchId;

    @Column(name = "counted_quantity", nullable = false, precision = 19, scale = 3)
    private BigDecimal countedQuantity;

    protected InventoryCountLineJpaEntity() {
    }

    void setInventoryCount(InventoryCountJpaEntity inventoryCount) {
        this.inventoryCount = inventoryCount;
    }

    void updateFromDomain(InventoryCountLine line) {
        id = UUID.randomUUID();
        batchId = line.batchId();
        countedQuantity = line.countedQuantity().value();
    }

    InventoryCountLine toDomain() {
        return new InventoryCountLine(batchId, Quantity.of(countedQuantity));
    }
}
