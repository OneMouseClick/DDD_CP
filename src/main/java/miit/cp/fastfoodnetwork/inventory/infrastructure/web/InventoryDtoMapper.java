package miit.cp.fastfoodnetwork.inventory.infrastructure.web;

import miit.cp.fastfoodnetwork.inventory.application.model.StockItemView;
import miit.cp.fastfoodnetwork.inventory.domain.CriticalStockAlert;
import miit.cp.fastfoodnetwork.inventory.domain.InventoryCount;
import miit.cp.fastfoodnetwork.inventory.domain.StockBatch;
import miit.cp.fastfoodnetwork.inventory.domain.StockMovement;
import miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto.CriticalStockAlertResponse;
import miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto.InventoryCountLineResponse;
import miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto.InventoryCountResponse;
import miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto.StockBatchResponse;
import miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto.StockItemResponse;
import miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto.StockMovementResponse;

public final class InventoryDtoMapper {

    private InventoryDtoMapper() {
    }

    public static StockItemResponse toResponse(StockItemView item) {
        return new StockItemResponse(
                item.productId(),
                item.productName(),
                item.unit(),
                item.criticalThreshold(),
                item.availableQuantity(),
                item.version(),
                item.batches().stream().map(InventoryDtoMapper::toResponse).toList());
    }

    public static StockBatchResponse toResponse(StockBatch batch) {
        return new StockBatchResponse(
                batch.getId(),
                batch.getProductId(),
                batch.getReceptionId(),
                batch.getSourceKey(),
                batch.getExpiryDate(),
                batch.getQuantity().value(),
                batch.getReceivedAt(),
                batch.getStatus());
    }

    public static StockMovementResponse toResponse(StockMovement movement) {
        return new StockMovementResponse(
                movement.id(),
                movement.productId(),
                movement.batchId(),
                movement.type(),
                movement.quantity().value(),
                movement.reference(),
                movement.occurredAt());
    }

    public static InventoryCountResponse toResponse(InventoryCount count) {
        return new InventoryCountResponse(
                count.getId(),
                count.getProductId(),
                count.getStockVersion(),
                count.getStatus(),
                count.getTakenAt(),
                count.getAdjustedAt(),
                count.getLines().stream()
                        .map(line -> new InventoryCountLineResponse(
                                line.batchId(), line.countedQuantity().value()))
                        .toList());
    }

    public static CriticalStockAlertResponse toResponse(CriticalStockAlert alert) {
        return new CriticalStockAlertResponse(
                alert.id(),
                alert.productId(),
                alert.availableQuantity(),
                alert.threshold(),
                alert.occurredAt());
    }
}
