package miit.cp.fastfoodnetwork.orders.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import miit.cp.fastfoodnetwork.orders.domain.event.CustomerOrderCompleted;
import miit.cp.fastfoodnetwork.orders.domain.event.CustomerOrderPlaced;
import miit.cp.fastfoodnetwork.orders.domain.event.CustomerOrderReady;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;
import org.junit.jupiter.api.Test;

class CustomerOrderTest {

    private static final Instant NOW = Instant.parse("2026-12-20T10:00:00Z");
    private static final UUID DISH_ID = UUID.randomUUID();

    @Test
    void draftAllowsItemsAndEmptyOrderCannotBePlaced() {
        CustomerOrder order = CustomerOrder.createDraft(NOW);
        assertThrows(InvalidStateException.class, () -> order.place(NOW));

        order.addItem(DISH_ID, "Бургер", Money.of(new BigDecimal("350.00")), 2, NOW);
        var event = order.place(NOW.plusSeconds(1));

        assertTrue(event instanceof CustomerOrderPlaced);
        assertEquals(OrderStatus.PLACED, order.getStatus());
        assertEquals(new BigDecimal("700.00"), order.getTotalAmount().amount());
    }

    @Test
    void placedOrderCompositionIsFixedAndSnapshotIsUsed() {
        CustomerOrder order = placedOrder();
        var item = order.getItems().getFirst();

        assertThrows(InvalidStateException.class,
                () -> order.addItem(DISH_ID, "Другой", Money.of(BigDecimal.TEN), 1, NOW));
        assertThrows(InvalidStateException.class,
                () -> order.changeItemQuantity(item.getId(), 5, NOW));
        assertThrows(InvalidStateException.class,
                () -> order.removeItem(item.getId(), NOW));
    }

    @Test
    void orderBecomesReadyOnlyAfterAllItemsArePrepared() {
        CustomerOrder order = placedOrderWithTwoItems();
        order.startCooking(NOW.plusSeconds(1));
        UUID firstItem = order.getItems().get(0).getId();
        UUID secondItem = order.getItems().get(1).getId();

        var firstEvents = order.markItemPrepared(firstItem, NOW.plusSeconds(2));
        assertFalse(order.allItemsPrepared());
        assertEquals(OrderStatus.COOKING, order.getStatus());
        assertEquals(1, firstEvents.size());

        var secondEvents = order.markItemPrepared(secondItem, NOW.plusSeconds(3));
        assertEquals(OrderStatus.READY, order.getStatus());
        assertTrue(secondEvents.stream().anyMatch(CustomerOrderReady.class::isInstance));
    }

    @Test
    void onlyReadyOrderCanBeCompleted() {
        CustomerOrder order = placedOrderWithTwoItems();
        order.startCooking(NOW.plusSeconds(1));
        UUID firstItem = order.getItems().get(0).getId();
        UUID secondItem = order.getItems().get(1).getId();
        order.markItemPrepared(firstItem, NOW.plusSeconds(2));

        assertThrows(InvalidStateException.class, () -> order.complete(NOW.plusSeconds(3)));
        order.markItemPrepared(secondItem, NOW.plusSeconds(3));

        var event = order.complete(NOW.plusSeconds(4));
        assertTrue(event instanceof CustomerOrderCompleted);
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
    }

    @Test
    void cancelAllowedOnlyBeforeCooking() {
        CustomerOrder draft = CustomerOrder.createDraft(NOW);
        draft.cancel(NOW);
        assertEquals(OrderStatus.CANCELLED, draft.getStatus());

        CustomerOrder placed = placedOrder();
        placed.cancel(NOW.plusSeconds(1));
        assertEquals(OrderStatus.CANCELLED, placed.getStatus());

        CustomerOrder cooking = placedOrder();
        cooking.startCooking(NOW.plusSeconds(1));
        assertThrows(InvalidStateException.class, () -> cooking.cancel(NOW.plusSeconds(2)));
    }

    private CustomerOrder placedOrder() {
        CustomerOrder order = CustomerOrder.createDraft(NOW);
        order.addItem(DISH_ID, "Бургер", Money.of(new BigDecimal("350.00")), 1, NOW);
        order.place(NOW.plusSeconds(1));
        return order;
    }

    private CustomerOrder placedOrderWithTwoItems() {
        CustomerOrder order = CustomerOrder.createDraft(NOW);
        order.addItem(DISH_ID, "Бургер", Money.of(new BigDecimal("350.00")), 1, NOW);
        order.addItem(UUID.randomUUID(), "Напиток", Money.of(new BigDecimal("120.00")), 1, NOW);
        order.place(NOW.plusSeconds(1));
        return order;
    }
}
