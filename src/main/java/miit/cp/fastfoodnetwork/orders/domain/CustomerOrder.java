package miit.cp.fastfoodnetwork.orders.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.orders.domain.event.CookingStarted;
import miit.cp.fastfoodnetwork.orders.domain.event.CustomerOrderCancelled;
import miit.cp.fastfoodnetwork.orders.domain.event.CustomerOrderCompleted;
import miit.cp.fastfoodnetwork.orders.domain.event.CustomerOrderCreated;
import miit.cp.fastfoodnetwork.orders.domain.event.CustomerOrderPlaced;
import miit.cp.fastfoodnetwork.orders.domain.event.CustomerOrderReady;
import miit.cp.fastfoodnetwork.orders.domain.event.DishPrepared;
import miit.cp.fastfoodnetwork.orders.domain.event.OrderItemAdded;
import miit.cp.fastfoodnetwork.orders.domain.event.OrderItemChanged;
import miit.cp.fastfoodnetwork.orders.domain.event.OrderItemRemoved;
import miit.cp.fastfoodnetwork.orders.domain.event.OrderEvent;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;
import miit.cp.fastfoodnetwork.shared.domain.NotFoundException;

public final class CustomerOrder {

    private final UUID id;
    private final List<OrderItem> items;
    private OrderStatus status;
    private Money totalAmount;
    private final Instant createdAt;
    private Instant placedAt;
    private Instant cookingStartedAt;
    private Instant readyAt;
    private Instant completedAt;
    private Instant cancelledAt;

    public CustomerOrder(
            UUID id,
            List<OrderItem> items,
            OrderStatus status,
            Money totalAmount,
            Instant createdAt,
            Instant placedAt,
            Instant cookingStartedAt,
            Instant readyAt,
            Instant completedAt,
            Instant cancelledAt) {
        this.id = required(id, "Идентификатор заказа обязателен");
        this.items = new ArrayList<>(items == null ? List.of() : items);
        this.status = required(status, "Статус заказа обязателен");
        this.totalAmount = required(totalAmount, "Сумма заказа обязательна");
        this.createdAt = required(createdAt, "Время создания заказа обязательно");
        this.placedAt = placedAt;
        this.cookingStartedAt = cookingStartedAt;
        this.readyAt = readyAt;
        this.completedAt = completedAt;
        this.cancelledAt = cancelledAt;
    }

    public static CustomerOrder createDraft(Instant now) {
        return new CustomerOrder(
                UUID.randomUUID(), List.of(), OrderStatus.DRAFT, Money.zero(), now,
                null, null, null, null, null);
    }

    public CustomerOrderCreated createdEvent() {
        return new CustomerOrderCreated(id, createdAt);
    }

    public OrderItemAdded addItem(
            UUID dishId, String dishName, Money unitPrice, int quantity, Instant now) {
        requireStatus(OrderStatus.DRAFT, "Состав заказа можно изменять только в DRAFT");
        OrderItem item = OrderItem.create(dishId, dishName, unitPrice, quantity, now);
        items.add(item);
        recalculateDraftTotal();
        return new OrderItemAdded(id, item.getId(), now);
    }

    public OrderItemChanged changeItemQuantity(UUID itemId, int quantity, Instant now) {
        requireStatus(OrderStatus.DRAFT, "Состав заказа можно изменять только в DRAFT");
        OrderItem item = findItem(itemId);
        item.changeQuantity(quantity);
        recalculateDraftTotal();
        return new OrderItemChanged(id, itemId, now);
    }

    public OrderItemRemoved removeItem(UUID itemId, Instant now) {
        requireStatus(OrderStatus.DRAFT, "Состав заказа можно изменять только в DRAFT");
        OrderItem item = findItem(itemId);
        items.remove(item);
        recalculateDraftTotal();
        return new OrderItemRemoved(id, itemId, now);
    }

    public CustomerOrderPlaced place(Instant now) {
        requireStatus(OrderStatus.DRAFT, "Передать на кухню можно только черновик");
        if (items.isEmpty()) {
            throw new InvalidStateException("Нельзя передать на кухню пустой заказ");
        }
        totalAmount = calculateTotal();
        status = OrderStatus.PLACED;
        placedAt = required(now, "Время размещения обязательно");
        return new CustomerOrderPlaced(id, totalAmount.amount(), placedAt);
    }

    public CookingStarted startCooking(Instant now) {
        requireStatus(OrderStatus.PLACED, "Начать приготовление можно только для размещённого заказа");
        status = OrderStatus.COOKING;
        cookingStartedAt = required(now, "Время начала приготовления обязательно");
        return new CookingStarted(id, cookingStartedAt);
    }

    public List<OrderEvent> markItemPrepared(UUID itemId, Instant now) {
        if (status != OrderStatus.COOKING) {
            throw new InvalidStateException(
                    "Отметить готовность позиции можно только в статусе COOKING");
        }
        OrderItem item = findItem(itemId);
        item.markPrepared(now);
        List<OrderEvent> events = new ArrayList<>();
        events.add(new DishPrepared(id, itemId, allItemsPrepared(), now));
        if (allItemsPrepared()) {
            status = OrderStatus.READY;
            readyAt = now;
            events.add(new CustomerOrderReady(id, now));
        }
        return events;
    }

    public CustomerOrderCompleted complete(Instant now) {
        requireStatus(OrderStatus.READY, "Выдать можно только готовый заказ");
        status = OrderStatus.COMPLETED;
        completedAt = required(now, "Время выдачи обязательно");
        return new CustomerOrderCompleted(id, id, totalAmount.amount(), completedAt);
    }

    public CustomerOrderCancelled cancel(Instant now) {
        if (status != OrderStatus.DRAFT && status != OrderStatus.PLACED) {
            throw new InvalidStateException(
                    "Отмена допускается только до начала приготовления");
        }
        status = OrderStatus.CANCELLED;
        cancelledAt = required(now, "Время отмены обязательно");
        return new CustomerOrderCancelled(id, cancelledAt);
    }

    public boolean allItemsPrepared() {
        return !items.isEmpty() && items.stream().allMatch(OrderItem::isPrepared);
    }

    private void recalculateDraftTotal() {
        totalAmount = calculateTotal();
    }

    private Money calculateTotal() {
        return items.stream()
                .map(OrderItem::lineTotal)
                .reduce(Money.zero(), Money::add);
    }

    private OrderItem findItem(UUID itemId) {
        return items.stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Позиция заказа не найдена"));
    }

    private void requireStatus(OrderStatus expected, String message) {
        if (status != expected) {
            throw new InvalidStateException(message);
        }
    }

    public UUID getId() {
        return id;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Money getTotalAmount() {
        return totalAmount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }

    public Instant getCookingStartedAt() {
        return cookingStartedAt;
    }

    public Instant getReadyAt() {
        return readyAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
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
}
