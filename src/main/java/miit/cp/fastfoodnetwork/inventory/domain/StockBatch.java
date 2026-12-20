package miit.cp.fastfoodnetwork.inventory.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;
import miit.cp.fastfoodnetwork.shared.domain.RestaurantDate;

public final class StockBatch {

    private final UUID id;
    private final UUID productId;
    private final UUID receptionId;
    private final String sourceKey;
    private final LocalDate expiryDate;
    private Quantity quantity;
    private final Instant receivedAt;
    private BatchStatus status;

    public StockBatch(
            UUID id,
            UUID productId,
            UUID receptionId,
            String sourceKey,
            LocalDate expiryDate,
            Quantity quantity,
            Instant receivedAt,
            BatchStatus status) {
        this.id = required(id, "Идентификатор партии обязателен");
        this.productId = required(productId, "Идентификатор продукта обязателен");
        this.receptionId = required(receptionId, "Идентификатор оприходования обязателен");
        this.sourceKey = requiredText(sourceKey, "Ключ источника партии обязателен");
        this.expiryDate = required(expiryDate, "Срок годности обязателен");
        this.quantity = required(quantity, "Количество партии обязательно");
        this.receivedAt = required(receivedAt, "Время поступления обязательно");
        this.status = required(status, "Статус партии обязателен");
    }

    public static StockBatch create(
            UUID productId,
            UUID receptionId,
            String sourceKey,
            LocalDate expiryDate,
            Quantity quantity,
            Instant now) {
        return new StockBatch(
                UUID.randomUUID(),
                productId,
                receptionId,
                sourceKey,
                expiryDate,
                Quantity.positive(quantity.value()),
                now,
                BatchStatus.AVAILABLE);
    }

    public boolean isAvailableOn(LocalDate restaurantDate) {
        return status == BatchStatus.AVAILABLE
                && quantity.isPositive()
                && !expiryDate.isBefore(restaurantDate);
    }

    public boolean isExpiredOn(LocalDate restaurantDate) {
        return quantity.isPositive() && expiryDate.isBefore(restaurantDate);
    }

    public Quantity consume(Quantity requested, LocalDate restaurantDate) {
        if (!isAvailableOn(restaurantDate)) {
            throw new InvalidDataException("Партия недоступна для расхода");
        }
        if (!quantity.greaterThanOrEqual(requested)) {
            throw new InvalidDataException("Недостаточно остатка в партии");
        }
        quantity = quantity.subtract(requested);
        if (quantity.isZero()) {
            status = BatchStatus.DEPLETED;
        }
        return requested;
    }

    public Quantity writeOffExpired(LocalDate restaurantDate) {
        if (!isExpiredOn(restaurantDate)) {
            return Quantity.zero();
        }
        Quantity writtenOff = quantity;
        quantity = Quantity.zero();
        status = BatchStatus.EXPIRED;
        return writtenOff;
    }

    public Quantity applyCount(Quantity countedQuantity, LocalDate restaurantDate) {
        if (isExpiredOn(restaurantDate)) {
            throw new InvalidDataException("Просроченная партия должна быть списана до инвентаризации");
        }
        Quantity difference = countedQuantity.value().compareTo(quantity.value()) >= 0
                ? countedQuantity.subtract(quantity)
                : quantity.subtract(countedQuantity);
        quantity = countedQuantity;
        status = countedQuantity.isZero() ? BatchStatus.DEPLETED : BatchStatus.AVAILABLE;
        return difference;
    }

    public UUID getId() {
        return id;
    }

    public UUID getProductId() {
        return productId;
    }

    public UUID getReceptionId() {
        return receptionId;
    }

    public String getSourceKey() {
        return sourceKey;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public Quantity getQuantity() {
        return quantity;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public BatchStatus getStatus() {
        return status;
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
}
