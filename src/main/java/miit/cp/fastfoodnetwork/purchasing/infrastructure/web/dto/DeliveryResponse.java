package miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.domain.DeliveryStatus;
import miit.cp.fastfoodnetwork.purchasing.domain.InspectionResult;

public record DeliveryResponse(
        UUID id,
        UUID supplyOrderId,
        UUID supplierId,
        DeliveryStatus status,
        InspectionResult inspectionResult,
        String inspectionComment,
        String rejectionReason,
        String externalDispatchReference,
        UUID stockReceptionId,
        Instant createdAt,
        Instant dispatchedAt,
        Instant arrivedAt,
        Instant checkedAt,
        Instant acceptedAt,
        Instant rejectedAt,
        Instant returnRequestedAt,
        Instant returnedAt,
        Instant cancelledAt,
        List<DeliveryLineResponse> lines) {
}
