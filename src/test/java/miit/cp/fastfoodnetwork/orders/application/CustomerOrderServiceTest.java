package miit.cp.fastfoodnetwork.orders.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.orders.application.command.AddOrderItemCommand;
import miit.cp.fastfoodnetwork.orders.application.model.MenuDish;
import miit.cp.fastfoodnetwork.orders.application.port.out.CustomerOrderRepository;
import miit.cp.fastfoodnetwork.orders.application.port.out.MenuCatalogPort;
import miit.cp.fastfoodnetwork.orders.application.port.out.OrderOutboxPort;
import miit.cp.fastfoodnetwork.orders.application.service.CustomerOrderService;
import miit.cp.fastfoodnetwork.orders.domain.CustomerOrder;
import miit.cp.fastfoodnetwork.orders.domain.OrderStatus;
import miit.cp.fastfoodnetwork.shared.application.RestaurantClock;
import org.junit.jupiter.api.Test;

class CustomerOrderServiceTest {

    private static final UUID DISH_ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-12-20T10:00:00Z");

    private final InMemoryOrders orders = new InMemoryOrders();
    private final RecordingOutbox outbox = new RecordingOutbox();
    private final RestaurantClock clock = () -> NOW;
    private final CustomerOrderService service = new CustomerOrderService(
            orders,
            new StaticMenu(),
            outbox,
            clock);

    @Test
    void completingOrderCreatesOutboxEventInSameApplicationCall() {
        CustomerOrder order = service.createDraft();
        service.addItem(new AddOrderItemCommand(order.getId(), DISH_ID, 2));
        service.place(order.getId());
        service.startCooking(order.getId());
        service.markItemPrepared(order.getId(), order.getItems().getFirst().getId());
        service.complete(order.getId());

        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        assertEquals(1, outbox.events.size());
        assertEquals(order.getId(), outbox.events.getFirst().orderId());
        assertEquals(new BigDecimal("700.00"), outbox.events.getFirst().totalAmount());
    }

    @Test
    void cancelledOrderDoesNotCreateCompletionEvent() {
        CustomerOrder order = service.createDraft();
        service.addItem(new AddOrderItemCommand(order.getId(), DISH_ID, 1));
        service.cancel(order.getId());

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals(0, outbox.events.size());
    }

    private static final class StaticMenu implements MenuCatalogPort {

        @Override
        public Optional<MenuDish> findDish(UUID dishId) {
            return Optional.of(new MenuDish(
                    DISH_ID, "Бургер", new BigDecimal("350.00"), true));
        }

        @Override
        public List<MenuDish> findAll() {
            return List.of(findDish(DISH_ID).orElseThrow());
        }
    }

    private record Event(UUID id, UUID orderId, BigDecimal totalAmount, Instant occurredAt) {
    }

    private static final class RecordingOutbox implements OrderOutboxPort {

        private final List<Event> events = new ArrayList<>();

        @Override
        public void appendCustomerOrderCompleted(
                UUID eventId, UUID orderId, BigDecimal totalAmount, Instant occurredAt) {
            events.add(new Event(eventId, orderId, totalAmount, occurredAt));
        }
    }

    private static final class InMemoryOrders implements CustomerOrderRepository {

        private final Map<UUID, CustomerOrder> values = new LinkedHashMap<>();

        @Override
        public Optional<CustomerOrder> findById(UUID id) {
            return Optional.ofNullable(values.get(id));
        }

        @Override
        public List<CustomerOrder> findAll() {
            return new ArrayList<>(values.values());
        }

        @Override
        public void save(CustomerOrder order) {
            values.put(order.getId(), order);
        }
    }
}
