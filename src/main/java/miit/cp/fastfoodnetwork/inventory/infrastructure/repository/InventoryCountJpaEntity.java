package miit.cp.fastfoodnetwork.inventory.infrastructure.repository;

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
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.domain.InventoryCountStatus;

@Entity
@Table(name = "inventory_inventory_count")
public class InventoryCountJpaEntity {

    @Id
    private UUID id;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "stock_version", nullable = false)
    private long stockVersion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InventoryCountStatus status;

    @Column(name = "taken_at", nullable = false)
    private Instant takenAt;

    @Column(name = "adjusted_at")
    private Instant adjustedAt;

    @OneToMany(mappedBy = "inventoryCount", cascade = CascadeType.ALL, orphanRemoval = true,
            fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    private List<InventoryCountLineJpaEntity> lines = new ArrayList<>();

    protected InventoryCountJpaEntity() {
    }

    static InventoryCountJpaEntity fromDomain(
            miit.cp.fastfoodnetwork.inventory.domain.InventoryCount count) {
        InventoryCountJpaEntity entity = new InventoryCountJpaEntity();
        entity.updateFromDomain(count);
        return entity;
    }

    void updateFromDomain(miit.cp.fastfoodnetwork.inventory.domain.InventoryCount count) {
        id = count.getId();
        productId = count.getProductId();
        stockVersion = count.getStockVersion();
        status = count.getStatus();
        takenAt = count.getTakenAt();
        adjustedAt = count.getAdjustedAt();
        if (lines.isEmpty()) {
            for (var line : count.getLines()) {
                InventoryCountLineJpaEntity entity = new InventoryCountLineJpaEntity();
                entity.setInventoryCount(this);
                entity.updateFromDomain(line);
                lines.add(entity);
            }
        }
    }

    UUID getId() {
        return id;
    }

    UUID getProductId() {
        return productId;
    }

    long getStockVersion() {
        return stockVersion;
    }

    InventoryCountStatus getStatus() {
        return status;
    }

    Instant getTakenAt() {
        return takenAt;
    }

    Instant getAdjustedAt() {
        return adjustedAt;
    }

    List<InventoryCountLineJpaEntity> getLines() {
        return lines;
    }
}
