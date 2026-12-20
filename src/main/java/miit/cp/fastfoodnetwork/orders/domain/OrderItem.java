package miit.cp.fastfoodnetwork.orders.domain;

import java.time.Instant;
import java.util.UUID;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;

public final class OrderItem {

    private final UUID id;
    private final UUID dishId;
    private String dishName;
    private Money unitPrice;
    private int quantity;
    private boolean prepared;
    private Instant preparedAt;
    private final Instant createdAt;

    public OrderItem(
            UUID id,
            UUID dishId,
            String dishName,
            Money unitPrice,
            int quantity,
            boolean prepared,
            Instant preparedAt,
            Instant createdAt) {
        this.id = required(id, "Идентификатор позиции обязателен");
        this.dishId = required(dishId, "Идентификатор блюда обязателен");
        this.dishName = requiredText(dishName, "Название блюда обязательно");
        this.unitPrice = required(unitPrice, "Цена блюда обязательна");
        this.quantity = validateQuantity(quantity);
        this.prepared = prepared;
        this.preparedAt = preparedAt;
        this.createdAt = required(createdAt, "Время добавления позиции обязательно");
    }

    public static OrderItem create(
            UUID dishId, String dishName, Money unitPrice, int quantity, Instant now) {
        return new OrderItem(
                UUID.randomUUID(), dishId, dishName, unitPrice, quantity, false, null, now);
    }

    public void changeQuantity(int newQuantity) {
        quantity = validateQuantity(newQuantity);
    }

    public void freeze(Money price) {
        unitPrice = required(price, "Цена блюда обязательна");
    }

    public void markPrepared(Instant now) {
        if (prepared) {
            throw new InvalidDataException("Позиция уже приготовлена");
        }
        prepared = true;
        preparedAt = now;
    }

    public Money lineTotal() {
        return unitPrice.multiply(quantity);
    }

    public UUID getId() {
        return id;
    }

    public UUID getDishId() {
        return dishId;
    }

    public String getDishName() {
        return dishName;
    }

    public Money getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isPrepared() {
        return prepared;
    }

    public Instant getPreparedAt() {
        return preparedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    private static int validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new InvalidDataException("Количество позиции должно быть положительным");
        }
        return quantity;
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
