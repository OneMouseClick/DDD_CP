package miit.cp.fastfoodnetwork.purchasing.infrastructure.web;

import miit.cp.fastfoodnetwork.purchasing.application.model.ProductInfo;
import miit.cp.fastfoodnetwork.purchasing.application.model.SupplierInfo;
import miit.cp.fastfoodnetwork.purchasing.domain.Delivery;
import miit.cp.fastfoodnetwork.purchasing.domain.DeliveryLine;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrder;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrderLine;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.DeliveryLineResponse;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.DeliveryResponse;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.ProductResponse;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.SupplierResponse;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.SupplyOrderLineResponse;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.SupplyOrderResponse;

public final class PurchasingDtoMapper {

    private PurchasingDtoMapper() {
    }

    public static SupplyOrderResponse toResponse(SupplyOrder order) {
        return new SupplyOrderResponse(
                order.getId(),
                order.getSupplierId(),
                order.getSupplierName(),
                order.getStatus(),
                order.getSupplierResponseComment(),
                order.getCreatedAt(),
                order.getSentAt(),
                order.getRespondedAt(),
                order.getLines().stream().map(PurchasingDtoMapper::toResponse).toList());
    }

    public static SupplyOrderLineResponse toResponse(SupplyOrderLine line) {
        return new SupplyOrderLineResponse(
                line.getId(),
                line.getProductId(),
                line.getProductName(),
                line.getUnit(),
                line.getQuantity().value(),
                line.getCreatedAt());
    }

    public static DeliveryResponse toResponse(Delivery delivery) {
        return new DeliveryResponse(
                delivery.getId(),
                delivery.getSupplyOrderId(),
                delivery.getSupplierId(),
                delivery.getStatus(),
                delivery.getInspectionResult(),
                delivery.getInspectionComment(),
                delivery.getRejectionReason(),
                delivery.getExternalDispatchReference(),
                delivery.getStockReceptionId(),
                delivery.getCreatedAt(),
                delivery.getDispatchedAt(),
                delivery.getArrivedAt(),
                delivery.getCheckedAt(),
                delivery.getAcceptedAt(),
                delivery.getRejectedAt(),
                delivery.getReturnRequestedAt(),
                delivery.getReturnedAt(),
                delivery.getCancelledAt(),
                delivery.getLines().stream().map(PurchasingDtoMapper::toResponse).toList());
    }

    public static DeliveryLineResponse toResponse(DeliveryLine line) {
        return new DeliveryLineResponse(
                line.id(),
                line.productId(),
                line.productName(),
                line.unit(),
                line.quantity().value(),
                line.createdAt());
    }

    public static SupplierResponse toResponse(SupplierInfo supplier) {
        return new SupplierResponse(supplier.id(), supplier.name());
    }

    public static ProductResponse toResponse(ProductInfo product) {
        return new ProductResponse(product.id(), product.name(), product.unit());
    }
}
