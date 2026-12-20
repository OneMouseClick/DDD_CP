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
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import miit.cp.fastfoodnetwork.purchasing.domain.Delivery;
import miit.cp.fastfoodnetwork.purchasing.domain.DeliveryLine;
import miit.cp.fastfoodnetwork.purchasing.domain.DeliveryStatus;
import miit.cp.fastfoodnetwork.purchasing.domain.InspectionResult;

@Entity
@Table(name = "purchasing_delivery")
public class DeliveryJpaEntity {

    @Id
    private UUID id;

    @Column(name = "supply_order_id", nullable = false, unique = true)
    private UUID supplyOrderId;

    @Column(name = "supplier_id", nullable = false)
    private UUID supplierId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "inspection_result")
    private InspectionResult inspectionResult;

    @Column(name = "inspection_comment", length = 1000)
    private String inspectionComment;

    @Column(name = "rejection_reason", length = 1000)
    private String rejectionReason;

    @Column(name = "external_dispatch_reference")
    private String externalDispatchReference;

    @Column(name = "stock_reception_id")
    private UUID stockReceptionId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "dispatched_at")
    private Instant dispatchedAt;

    @Column(name = "arrived_at")
    private Instant arrivedAt;

    @Column(name = "checked_at")
    private Instant checkedAt;

    @Column(name = "accepted_at")
    private Instant acceptedAt;

    @Column(name = "rejected_at")
    private Instant rejectedAt;

    @Column(name = "return_requested_at")
    private Instant returnRequestedAt;

    @Column(name = "returned_at")
    private Instant returnedAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Version
    @Column(nullable = false)
    private long version;

    @OneToMany(mappedBy = "delivery", cascade = CascadeType.ALL, orphanRemoval = true,
            fetch = FetchType.LAZY)
    @OrderBy("createdAt ASC")
    private List<DeliveryLineJpaEntity> lines = new ArrayList<>();

    protected DeliveryJpaEntity() {
    }

    static DeliveryJpaEntity fromDomain(Delivery delivery) {
        DeliveryJpaEntity entity = new DeliveryJpaEntity();
        entity.updateFromDomain(delivery);
        return entity;
    }

    void updateFromDomain(Delivery delivery) {
        id = delivery.getId();
        supplyOrderId = delivery.getSupplyOrderId();
        supplierId = delivery.getSupplierId();
        status = delivery.getStatus();
        inspectionResult = delivery.getInspectionResult();
        inspectionComment = delivery.getInspectionComment();
        rejectionReason = delivery.getRejectionReason();
        externalDispatchReference = delivery.getExternalDispatchReference();
        stockReceptionId = delivery.getStockReceptionId();
        createdAt = delivery.getCreatedAt();
        dispatchedAt = delivery.getDispatchedAt();
        arrivedAt = delivery.getArrivedAt();
        checkedAt = delivery.getCheckedAt();
        acceptedAt = delivery.getAcceptedAt();
        rejectedAt = delivery.getRejectedAt();
        returnRequestedAt = delivery.getReturnRequestedAt();
        returnedAt = delivery.getReturnedAt();
        cancelledAt = delivery.getCancelledAt();
        replaceLines(delivery);
    }

    private void replaceLines(Delivery delivery) {
        var linesById = new HashMap<UUID, DeliveryLineJpaEntity>();
        for (DeliveryLineJpaEntity line : lines) {
            linesById.put(line.getId(), line);
        }
        var domainLineIds = delivery.getLines().stream()
                .map(DeliveryLine::id)
                .collect(Collectors.toSet());
        lines.removeIf(line -> !domainLineIds.contains(line.getId()));
        for (DeliveryLine domainLine : delivery.getLines()) {
            DeliveryLineJpaEntity entity = linesById.get(domainLine.id());
            if (entity == null) {
                entity = new DeliveryLineJpaEntity();
                entity.setDelivery(this);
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

    UUID getSupplyOrderId() {
        return supplyOrderId;
    }

    UUID getSupplierId() {
        return supplierId;
    }

    DeliveryStatus getStatus() {
        return status;
    }

    InspectionResult getInspectionResult() {
        return inspectionResult;
    }

    String getInspectionComment() {
        return inspectionComment;
    }

    String getRejectionReason() {
        return rejectionReason;
    }

    String getExternalDispatchReference() {
        return externalDispatchReference;
    }

    UUID getStockReceptionId() {
        return stockReceptionId;
    }

    Instant getCreatedAt() {
        return createdAt;
    }

    Instant getDispatchedAt() {
        return dispatchedAt;
    }

    Instant getArrivedAt() {
        return arrivedAt;
    }

    Instant getCheckedAt() {
        return checkedAt;
    }

    Instant getAcceptedAt() {
        return acceptedAt;
    }

    Instant getRejectedAt() {
        return rejectedAt;
    }

    Instant getReturnRequestedAt() {
        return returnRequestedAt;
    }

    Instant getReturnedAt() {
        return returnedAt;
    }

    Instant getCancelledAt() {
        return cancelledAt;
    }

    List<DeliveryLineJpaEntity> getLines() {
        return lines;
    }
}
