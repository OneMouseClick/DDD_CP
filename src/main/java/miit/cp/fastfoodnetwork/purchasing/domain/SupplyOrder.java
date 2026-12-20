package miit.cp.fastfoodnetwork.purchasing.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.domain.event.PurchasingEvent;
import miit.cp.fastfoodnetwork.purchasing.domain.event.SupplyOrderConfirmed;
import miit.cp.fastfoodnetwork.purchasing.domain.event.SupplyOrderCreated;
import miit.cp.fastfoodnetwork.purchasing.domain.event.SupplyOrderRejected;
import miit.cp.fastfoodnetwork.purchasing.domain.event.SupplyOrderSent;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;
import miit.cp.fastfoodnetwork.shared.domain.NotFoundException;

public final class SupplyOrder {

    private final UUID id;
    private final UUID supplierId;
    private final String supplierName;
    private final List<SupplyOrderLine> lines;
    private SupplyOrderStatus status;
    private String supplierResponseComment;
    private final Instant createdAt;
    private Instant sentAt;
    private Instant respondedAt;

    public SupplyOrder(
            UUID id,
            UUID supplierId,
            String supplierName,
            SupplyOrderStatus status,
            String supplierResponseComment,
            Instant createdAt,
            Instant sentAt,
            Instant respondedAt) {
        this(id, supplierId, supplierName, List.of(), status, supplierResponseComment,
                createdAt, sentAt, respondedAt);
    }

    public SupplyOrder(
            UUID id,
            UUID supplierId,
            String supplierName,
            List<SupplyOrderLine> lines,
            SupplyOrderStatus status,
            String supplierResponseComment,
            Instant createdAt,
            Instant sentAt,
            Instant respondedAt) {
        this.id = required(id, "Идентификатор заказа обязателен");
        this.supplierId = required(supplierId, "Идентификатор поставщика обязателен");
        this.supplierName = requiredText(supplierName, "Название поставщика обязательно");
        this.lines = new ArrayList<>(lines == null ? List.of() : lines);
        this.status = required(status, "Статус заказа обязателен");
        this.supplierResponseComment = normalizeComment(supplierResponseComment);
        this.createdAt = required(createdAt, "Время создания заказа обязательно");
        this.sentAt = sentAt;
        this.respondedAt = respondedAt;
    }

    public static SupplyOrder createDraft(UUID supplierId, String supplierName, Instant now) {
        return new SupplyOrder(
                UUID.randomUUID(),
                supplierId,
                supplierName,
                List.of(),
                SupplyOrderStatus.DRAFT,
                null,
                now,
                null,
                null);
    }

    public SupplyOrderCreated createdEvent() {
        return new SupplyOrderCreated(id, supplierId, createdAt);
    }

    public SupplyOrderLine addLine(
            UUID productId,
            String productName,
            String unit,
            Quantity quantity,
            Instant now) {
        requireDraft();
        SupplyOrderLine line = new SupplyOrderLine(
                UUID.randomUUID(), productId, productName, unit, quantity, now);
        lines.add(line);
        return line;
    }

    public void changeLine(UUID lineId, Quantity quantity) {
        requireDraft();
        findLine(lineId).changeQuantity(quantity);
    }

    public void removeLine(UUID lineId) {
        requireDraft();
        SupplyOrderLine line = findLine(lineId);
        lines.remove(line);
    }

    public void validateForSending() {
        requireDraft();
        if (lines.isEmpty()) {
            throw new InvalidStateException("Нельзя отправить пустой заказ поставщику");
        }
    }

    public SupplyOrderSent send(Instant now) {
        validateForSending();
        status = SupplyOrderStatus.SENT;
        sentAt = required(now, "Время отправки обязательно");
        return new SupplyOrderSent(id, sentAt);
    }

    public PurchasingEvent registerSupplierResponse(
            SupplierDecision decision, String comment, Instant now) {
        if (status != SupplyOrderStatus.SENT) {
            throw new InvalidStateException("Ответ поставщика допустим только для отправленного заказа");
        }
        SupplierDecision requiredDecision = required(decision, "Решение поставщика обязательно");
        Instant responseTime = required(now, "Время ответа поставщика обязательно");
        supplierResponseComment = normalizeComment(comment);
        respondedAt = responseTime;
        if (requiredDecision == SupplierDecision.CONFIRMED) {
            status = SupplyOrderStatus.CONFIRMED;
            return new SupplyOrderConfirmed(id, supplierResponseComment, responseTime);
        }
        status = SupplyOrderStatus.REJECTED;
        return new SupplyOrderRejected(id, supplierResponseComment, responseTime);
    }

    private SupplyOrderLine findLine(UUID lineId) {
        return lines.stream()
                .filter(line -> line.getId().equals(lineId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Строка заказа не найдена"));
    }

    private void requireDraft() {
        if (status != SupplyOrderStatus.DRAFT) {
            throw new InvalidStateException("Изменения разрешены только для черновика заказа");
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getSupplierId() {
        return supplierId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public List<SupplyOrderLine> getLines() {
        return List.copyOf(lines);
    }

    public SupplyOrderStatus getStatus() {
        return status;
    }

    public String getSupplierResponseComment() {
        return supplierResponseComment;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getSentAt() {
        return sentAt;
    }

    public Instant getRespondedAt() {
        return respondedAt;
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

    private static String normalizeComment(String comment) {
        return comment == null || comment.isBlank() ? null : comment.trim();
    }
}
