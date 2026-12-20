package miit.cp.fastfoodnetwork.inventory.infrastructure.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.domain.BatchStatus;
import miit.cp.fastfoodnetwork.inventory.domain.Quantity;
import miit.cp.fastfoodnetwork.inventory.domain.StockBatch;

@Entity
@Table(name = "inventory_stock_batch")
public class StockBatchJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private StockItemJpaEntity stockItem;

    @Column(name = "reception_id", nullable = false)
    private UUID receptionId;

    @Column(name = "source_key", nullable = false)
    private String sourceKey;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(nullable = false, precision = 19, scale = 3)
    private BigDecimal quantity;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BatchStatus status;

    protected StockBatchJpaEntity() {
    }

    void setStockItem(StockItemJpaEntity stockItem) {
        this.stockItem = stockItem;
    }

    void updateFromDomain(StockBatch batch) {
        id = batch.getId();
        receptionId = batch.getReceptionId();
        sourceKey = batch.getSourceKey();
        expiryDate = batch.getExpiryDate();
        quantity = batch.getQuantity().value();
        receivedAt = batch.getReceivedAt();
        status = batch.getStatus();
    }

    StockBatch toDomain(UUID productId) {
        return new StockBatch(
                id,
                productId,
                receptionId,
                sourceKey,
                expiryDate,
                Quantity.of(quantity),
                receivedAt,
                status);
    }

    UUID getId() {
        return id;
    }

    UUID getReceptionId() {
        return receptionId;
    }

    String getSourceKey() {
        return sourceKey;
    }

    LocalDate getExpiryDate() {
        return expiryDate;
    }

    BigDecimal getQuantity() {
        return quantity;
    }

    Instant getReceivedAt() {
        return receivedAt;
    }

    BatchStatus getStatus() {
        return status;
    }
}
