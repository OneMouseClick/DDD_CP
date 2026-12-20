package miit.cp.fastfoodnetwork.inventory.infrastructure.repository;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "inventory_stock_item")
public class StockItemJpaEntity {

    @Id
    @Column(name = "product_id")
    private UUID productId;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(nullable = false)
    private String unit;

    @Column(name = "critical_threshold", nullable = false, precision = 19, scale = 3)
    private BigDecimal criticalThreshold;

    @Version
    @Column(nullable = false)
    private long version;

    @OneToMany(mappedBy = "stockItem", cascade = CascadeType.ALL, orphanRemoval = true,
            fetch = FetchType.LAZY)
    @OrderBy("expiryDate ASC, receivedAt ASC")
    private List<StockBatchJpaEntity> batches = new ArrayList<>();

    protected StockItemJpaEntity() {
    }

    static StockItemJpaEntity fromDomain(
            miit.cp.fastfoodnetwork.inventory.domain.StockItem item) {
        StockItemJpaEntity entity = new StockItemJpaEntity();
        entity.updateFromDomain(item, true);
        return entity;
    }

    void updateFromDomain(miit.cp.fastfoodnetwork.inventory.domain.StockItem item) {
        updateFromDomain(item, false);
    }

    private void updateFromDomain(
            miit.cp.fastfoodnetwork.inventory.domain.StockItem item, boolean newEntity) {
        productId = item.getProductId();
        productName = item.getProductName();
        unit = item.getUnit();
        criticalThreshold = item.getCriticalThreshold().value();
        if (newEntity) {
            version = item.getVersion();
        }
        replaceBatches(item);
    }

    private void replaceBatches(miit.cp.fastfoodnetwork.inventory.domain.StockItem item) {
        var existing = new java.util.HashMap<UUID, StockBatchJpaEntity>();
        for (StockBatchJpaEntity batch : batches) {
            existing.put(batch.getId(), batch);
        }
        var domainIds = item.getBatches().stream()
                .map(batch -> batch.getId())
                .collect(java.util.stream.Collectors.toSet());
        batches.removeIf(batch -> !domainIds.contains(batch.getId()));
        for (var domainBatch : item.getBatches()) {
            StockBatchJpaEntity entity = existing.get(domainBatch.getId());
            if (entity == null) {
                entity = new StockBatchJpaEntity();
                entity.setStockItem(this);
                entity.updateFromDomain(domainBatch);
                batches.add(entity);
            } else {
                entity.updateFromDomain(domainBatch);
            }
        }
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

    BigDecimal getCriticalThreshold() {
        return criticalThreshold;
    }

    long getVersionValue() {
        return version;
    }

    List<StockBatchJpaEntity> getBatches() {
        return batches;
    }
}
