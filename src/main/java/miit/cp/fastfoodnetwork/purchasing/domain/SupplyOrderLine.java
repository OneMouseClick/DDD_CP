package miit.cp.fastfoodnetwork.purchasing.domain;

import java.time.Instant;
import java.util.UUID;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;

public final class SupplyOrderLine {

    private final UUID id;
    private final UUID productId;
    private final String productName;
    private final String unit;
    private Quantity quantity;
    private final Instant createdAt;

    public SupplyOrderLine(
            UUID id,
            UUID productId,
            String productName,
            String unit,
            Quantity quantity,
            Instant createdAt) {
        this.id = required(id, "Идентификатор строки заказа обязателен");
        this.productId = required(productId, "Идентификатор продукта обязателен");
        this.productName = requiredText(productName, "Название продукта обязательно");
        this.unit = requiredText(unit, "Единица измерения обязательна");
        this.quantity = required(quantity, "Количество обязательно");
        this.createdAt = required(createdAt, "Время создания строки обязательно");
    }

    public UUID getId() {
        return id;
    }

    public UUID getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getUnit() {
        return unit;
    }

    public Quantity getQuantity() {
        return quantity;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void changeQuantity(Quantity newQuantity) {
        quantity = required(newQuantity, "Количество обязательно");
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
