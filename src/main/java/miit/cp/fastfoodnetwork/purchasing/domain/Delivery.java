package miit.cp.fastfoodnetwork.purchasing.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.domain.event.DeliveryArrived;
import miit.cp.fastfoodnetwork.purchasing.domain.event.DeliveryCancelled;
import miit.cp.fastfoodnetwork.purchasing.domain.event.DeliveryDispatched;
import miit.cp.fastfoodnetwork.purchasing.domain.event.DeliveryExpected;
import miit.cp.fastfoodnetwork.purchasing.domain.event.ProductsAccepted;
import miit.cp.fastfoodnetwork.purchasing.domain.event.ProductsChecked;
import miit.cp.fastfoodnetwork.purchasing.domain.event.ProductsRejected;
import miit.cp.fastfoodnetwork.purchasing.domain.event.ProductsReturned;
import miit.cp.fastfoodnetwork.purchasing.domain.event.ReturnRequested;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;

public final class Delivery {

    private final UUID id;
    private final UUID supplyOrderId;
    private final UUID supplierId;
    private final List<DeliveryLine> lines;
    private DeliveryStatus status;
    private InspectionResult inspectionResult;
    private String inspectionComment;
    private String rejectionReason;
    private String externalDispatchReference;
    private UUID stockReceptionId;
    private final Instant createdAt;
    private Instant dispatchedAt;
    private Instant arrivedAt;
    private Instant checkedAt;
    private Instant acceptedAt;
    private Instant rejectedAt;
    private Instant returnRequestedAt;
    private Instant returnedAt;
    private Instant cancelledAt;

    public Delivery(
            UUID id,
            UUID supplyOrderId,
            UUID supplierId,
            List<DeliveryLine> lines,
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
            Instant cancelledAt) {
        this.id = required(id, "Идентификатор поставки обязателен");
        this.supplyOrderId = required(supplyOrderId, "Идентификатор заказа поставщику обязателен");
        this.supplierId = required(supplierId, "Идентификатор поставщика обязателен");
        this.lines = lines == null ? List.of() : List.copyOf(lines);
        this.status = required(status, "Статус поставки обязателен");
        this.inspectionResult = inspectionResult;
        this.inspectionComment = normalizeText(inspectionComment);
        this.rejectionReason = normalizeText(rejectionReason);
        this.externalDispatchReference = normalizeText(externalDispatchReference);
        this.stockReceptionId = stockReceptionId;
        this.createdAt = required(createdAt, "Время создания поставки обязательно");
        this.dispatchedAt = dispatchedAt;
        this.arrivedAt = arrivedAt;
        this.checkedAt = checkedAt;
        this.acceptedAt = acceptedAt;
        this.rejectedAt = rejectedAt;
        this.returnRequestedAt = returnRequestedAt;
        this.returnedAt = returnedAt;
        this.cancelledAt = cancelledAt;
    }

    public static Delivery schedule(SupplyOrder order, Instant now) {
        List<DeliveryLine> deliveryLines = order.getLines().stream()
                .map(line -> new DeliveryLine(
                        UUID.randomUUID(),
                        line.getProductId(),
                        line.getProductName(),
                        line.getUnit(),
                        line.getQuantity(),
                        now))
                .toList();
        return new Delivery(
                UUID.randomUUID(),
                order.getId(),
                order.getSupplierId(),
                deliveryLines,
                DeliveryStatus.EXPECTED,
                null,
                null,
                null,
                null,
                null,
                now,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null);
    }

    public DeliveryExpected expectedEvent() {
        return new DeliveryExpected(id, supplyOrderId, createdAt);
    }

    public DeliveryCancelled cancel(Instant now) {
        requireStatus(DeliveryStatus.EXPECTED, "Отменить можно только ожидаемую поставку");
        cancelledAt = required(now, "Время отмены обязательно");
        status = DeliveryStatus.CANCELLED;
        return new DeliveryCancelled(id, cancelledAt);
    }

    public DeliveryDispatched dispatch(String externalReference, Instant now) {
        requireStatus(DeliveryStatus.EXPECTED, "Отгрузить можно только ожидаемую поставку");
        dispatchedAt = required(now, "Время отгрузки обязательно");
        externalDispatchReference = requiredText(externalReference, "Ссылка на отгрузку обязательна");
        status = DeliveryStatus.DISPATCHED;
        return new DeliveryDispatched(id, dispatchedAt);
    }

    public DeliveryArrived arrive(Instant now) {
        requireStatus(DeliveryStatus.DISPATCHED, "Прибытие допустимо только для отгруженной поставки");
        arrivedAt = required(now, "Время прибытия обязательно");
        status = DeliveryStatus.ARRIVED;
        return new DeliveryArrived(id, arrivedAt);
    }

    public ProductsChecked check(InspectionResult result, String comment, Instant now) {
        requireStatus(DeliveryStatus.ARRIVED, "Проверить можно только прибывшую поставку");
        inspectionResult = required(result, "Результат проверки обязателен");
        inspectionComment = normalizeText(comment);
        checkedAt = required(now, "Время проверки обязательно");
        status = DeliveryStatus.CHECKED;
        return new ProductsChecked(id, inspectionResult == InspectionResult.PASSED, checkedAt);
    }

    public void validateAcceptance() {
        requireStatus(DeliveryStatus.CHECKED, "Принять можно только проверенную поставку");
        if (inspectionResult != InspectionResult.PASSED) {
            throw new InvalidStateException("Нельзя принять поставку с отрицательным результатом проверки");
        }
    }

    public ProductsAccepted accept(UUID receptionId, Instant now) {
        validateAcceptance();
        stockReceptionId = required(receptionId, "Идентификатор оприходования обязателен");
        acceptedAt = required(now, "Время приёмки обязательно");
        status = DeliveryStatus.ACCEPTED;
        return new ProductsAccepted(id, stockReceptionId, acceptedAt);
    }

    public ProductsRejected reject(String reason, Instant now) {
        requireStatus(DeliveryStatus.CHECKED, "Отклонить можно только проверенную поставку");
        if (inspectionResult != InspectionResult.FAILED) {
            throw new InvalidStateException("Отклонить поставку можно только после отрицательной проверки");
        }
        rejectionReason = requiredText(reason, "Причина отклонения обязательна");
        rejectedAt = required(now, "Время отклонения обязательно");
        status = DeliveryStatus.REJECTED;
        return new ProductsRejected(id, rejectionReason, rejectedAt);
    }

    public ReturnRequested requestReturn(Instant now) {
        requireStatus(DeliveryStatus.REJECTED, "Возврат можно запросить только для отклонённой поставки");
        returnRequestedAt = required(now, "Время запроса возврата обязательно");
        status = DeliveryStatus.RETURN_REQUESTED;
        return new ReturnRequested(id, returnRequestedAt);
    }

    public ProductsReturned confirmReturn(Instant now) {
        validateReturnConfirmation();
        returnedAt = required(now, "Время возврата обязательно");
        status = DeliveryStatus.RETURNED;
        return new ProductsReturned(id, returnedAt);
    }

    public void validateReturnConfirmation() {
        requireStatus(DeliveryStatus.RETURN_REQUESTED, "Подтвердить можно только запрошенный возврат");
    }

    private void requireStatus(DeliveryStatus expected, String message) {
        if (status != expected) {
            throw new InvalidStateException(message);
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getSupplyOrderId() {
        return supplyOrderId;
    }

    public UUID getSupplierId() {
        return supplierId;
    }

    public List<DeliveryLine> getLines() {
        return lines;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public InspectionResult getInspectionResult() {
        return inspectionResult;
    }

    public String getInspectionComment() {
        return inspectionComment;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public String getExternalDispatchReference() {
        return externalDispatchReference;
    }

    public UUID getStockReceptionId() {
        return stockReceptionId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getDispatchedAt() {
        return dispatchedAt;
    }

    public Instant getArrivedAt() {
        return arrivedAt;
    }

    public Instant getCheckedAt() {
        return checkedAt;
    }

    public Instant getAcceptedAt() {
        return acceptedAt;
    }

    public Instant getRejectedAt() {
        return rejectedAt;
    }

    public Instant getReturnRequestedAt() {
        return returnRequestedAt;
    }

    public Instant getReturnedAt() {
        return returnedAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    private static <T> T required(T value, String message) {
        if (value == null) {
            throw new InvalidDataException(message);
        }
        return value;
    }

    private static String requiredText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new InvalidDataException(message);
        }
        return value.trim();
    }

    private static String normalizeText(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
