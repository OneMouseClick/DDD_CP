package miit.cp.fastfoodnetwork.purchasing.infrastructure.repository;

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
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrderStatus;

@Entity
@Table(name = "purchasing_supply_order")
public class SupplyOrderJpaEntity {

    @Id
    private UUID id;

    @Column(name = "supplier_id", nullable = false)
    private UUID supplierId;

    @Column(name = "supplier_name", nullable = false)
    private String supplierName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SupplyOrderStatus status;

    @Column(name = "supplier_response_comment", length = 1000)
    private String supplierResponseComment;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "responded_at")
    private Instant respondedAt;

    @Version
    @Column(nullable = false)
    private long version;

    @OneToMany(mappedBy = "supplyOrder", cascade = CascadeType.ALL, orphanRemoval = true,
            fetch = FetchType.LAZY)
    @OrderBy("createdAt ASC")
    private List<SupplyOrderLineJpaEntity> lines = new ArrayList<>();

    protected SupplyOrderJpaEntity() {
    }

    static SupplyOrderJpaEntity fromDomain(
            miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrder order) {
        SupplyOrderJpaEntity entity = new SupplyOrderJpaEntity();
        entity.id = order.getId();
        entity.supplierId = order.getSupplierId();
        entity.supplierName = order.getSupplierName();
        entity.status = order.getStatus();
        entity.supplierResponseComment = order.getSupplierResponseComment();
        entity.createdAt = order.getCreatedAt();
        entity.sentAt = order.getSentAt();
        entity.respondedAt = order.getRespondedAt();
        entity.replaceLines(order);
        return entity;
    }

    void updateFromDomain(miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrder order) {
        supplierId = order.getSupplierId();
        supplierName = order.getSupplierName();
        status = order.getStatus();
        supplierResponseComment = order.getSupplierResponseComment();
        createdAt = order.getCreatedAt();
        sentAt = order.getSentAt();
        respondedAt = order.getRespondedAt();
        replaceLines(order);
    }

    private void replaceLines(miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrder order) {
        var linesById = new java.util.HashMap<UUID, SupplyOrderLineJpaEntity>();
        for (SupplyOrderLineJpaEntity line : lines) {
            linesById.put(line.getId(), line);
        }
        var domainLineIds = order.getLines().stream()
                .map(line -> line.getId())
                .collect(java.util.stream.Collectors.toSet());
        lines.removeIf(line -> !domainLineIds.contains(line.getId()));
        for (var domainLine : order.getLines()) {
            SupplyOrderLineJpaEntity entity = linesById.get(domainLine.getId());
            if (entity == null) {
                entity = new SupplyOrderLineJpaEntity();
                entity.setSupplyOrder(this);
                entity.updateFromDomain(domainLine);
                lines.add(entity);
            } else {
                entity.updateFromDomain(domainLine);
            }
        }
    }

    UUID getId() {
        return id;
    }

    UUID getSupplierId() {
        return supplierId;
    }

    String getSupplierName() {
        return supplierName;
    }

    SupplyOrderStatus getStatus() {
        return status;
    }

    String getSupplierResponseComment() {
        return supplierResponseComment;
    }

    Instant getCreatedAt() {
        return createdAt;
    }

    Instant getSentAt() {
        return sentAt;
    }

    Instant getRespondedAt() {
        return respondedAt;
    }

    List<SupplyOrderLineJpaEntity> getLines() {
        return lines;
    }
}
