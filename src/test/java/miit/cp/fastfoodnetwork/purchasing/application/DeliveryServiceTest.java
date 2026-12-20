package miit.cp.fastfoodnetwork.purchasing.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.DeliveryRepository;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.StockReceptionPort;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.SupplierGatewayPort;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.SupplyOrderRepository;
import miit.cp.fastfoodnetwork.purchasing.application.command.AcceptProductsCommand;
import miit.cp.fastfoodnetwork.purchasing.application.service.DeliveryService;
import miit.cp.fastfoodnetwork.purchasing.domain.Delivery;
import miit.cp.fastfoodnetwork.purchasing.domain.DeliveryStatus;
import miit.cp.fastfoodnetwork.purchasing.domain.InspectionResult;
import miit.cp.fastfoodnetwork.purchasing.domain.Quantity;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrder;
import miit.cp.fastfoodnetwork.shared.application.RestaurantClock;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;
import org.junit.jupiter.api.Test;

class DeliveryServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-20T10:00:00Z");

    private final InMemoryDeliveryRepository deliveries = new InMemoryDeliveryRepository();
    private final InMemorySupplyOrderRepository orders = new InMemorySupplyOrderRepository();
    private final CountingStockReception stockReception = new CountingStockReception();
    private final RestaurantClock clock = () -> NOW;
    private final DeliveryService service = new DeliveryService(
            deliveries,
            orders,
            new NoOpSupplierGateway(),
            stockReception,
            clock);

    @Test
    void acceptanceCallsStockReceptionOnce() {
        Delivery delivery = saveCheckedDelivery(InspectionResult.PASSED);
        LocalDate expiryDate = LocalDate.of(2026, 12, 31);

        Delivery accepted = service.acceptProducts(command(delivery, expiryDate));

        assertEquals(DeliveryStatus.ACCEPTED, accepted.getStatus());
        assertNotNull(accepted.getStockReceptionId());
        assertEquals(1, stockReception.calls);
        assertEquals(1, stockReception.lastRequest.lines().size());
        assertEquals(
                delivery.getId() + ":" + delivery.getLines().getFirst().id(),
                stockReception.lastRequest.lines().getFirst().idempotencyKey());
        assertEquals(expiryDate, stockReception.lastRequest.lines().getFirst().expiryDate());
    }

    @Test
    void repeatedAcceptanceDoesNotCallStockReceptionAgain() {
        Delivery delivery = saveCheckedDelivery(InspectionResult.PASSED);
        service.acceptProducts(command(delivery, LocalDate.of(2026, 12, 31)));

        assertThrows(InvalidStateException.class,
                () -> service.acceptProducts(command(delivery, LocalDate.of(2026, 12, 31))));
        assertEquals(1, stockReception.calls);
    }

    @Test
    void stockFailureDoesNotAcceptDelivery() {
        Delivery delivery = saveCheckedDelivery(InspectionResult.PASSED);
        stockReception.failure = new IllegalStateException("Склад недоступен");

        assertThrows(IllegalStateException.class,
                () -> service.acceptProducts(command(delivery, LocalDate.of(2026, 12, 31))));
        assertEquals(
                DeliveryStatus.CHECKED,
                deliveries.findById(delivery.getId()).orElseThrow().getStatus());
    }

    @Test
    void dispatchRequiresConfirmedSupplyOrder() {
        Delivery delivery = saveCheckedDelivery(InspectionResult.PASSED);
        orders.values.get(delivery.getSupplyOrderId()).registerSupplierResponse(
                miit.cp.fastfoodnetwork.purchasing.domain.SupplierDecision.CONFIRMED, null, NOW);
        Delivery expected = Delivery.schedule(
                orders.values.get(delivery.getSupplyOrderId()), NOW);
        deliveries.save(expected);

        Delivery dispatched = service.dispatch(
                new miit.cp.fastfoodnetwork.purchasing.application.command.DispatchDeliveryCommand(
                        expected.getId(), "DISPATCH-1"));

        assertEquals(DeliveryStatus.DISPATCHED, dispatched.getStatus());
    }

    private Delivery saveCheckedDelivery(InspectionResult result) {
        SupplyOrder order = SupplyOrder.createDraft(UUID.randomUUID(), "Поставщик", NOW);
        order.addLine(
                UUID.randomUUID(), "Мука", "кг", Quantity.of(new BigDecimal("10")), NOW);
        order.send(NOW);
        orders.save(order);
        Delivery delivery = Delivery.schedule(order, NOW);
        delivery.dispatch("DISPATCH-1", NOW.plusSeconds(1));
        delivery.arrive(NOW.plusSeconds(2));
        delivery.check(result, "Проверено", NOW.plusSeconds(3));
        deliveries.save(delivery);
        return delivery;
    }

    private AcceptProductsCommand command(Delivery delivery, LocalDate expiryDate) {
        return new AcceptProductsCommand(
                delivery.getId(),
                Map.of(delivery.getLines().getFirst().id(), expiryDate));
    }

    private static final class CountingStockReception implements StockReceptionPort {

        private int calls;
        private StockReceptionRequest lastRequest;
        private RuntimeException failure;

        @Override
        public UUID receive(StockReceptionRequest request) {
            calls++;
            lastRequest = request;
            if (failure != null) {
                throw failure;
            }
            return request.receptionId();
        }
    }

    private static final class NoOpSupplierGateway implements SupplierGatewayPort {

        @Override
        public void sendSupplyOrder(UUID supplyOrderId, UUID supplierId) {
        }

        @Override
        public void requestReturnPickup(UUID deliveryId, UUID supplierId) {
        }
    }

    private static final class InMemorySupplyOrderRepository implements SupplyOrderRepository {

        private final Map<UUID, SupplyOrder> values = new LinkedHashMap<>();

        @Override
        public Optional<SupplyOrder> findById(UUID id) {
            return Optional.ofNullable(values.get(id));
        }

        @Override
        public List<SupplyOrder> findAll() {
            return new ArrayList<>(values.values());
        }

        @Override
        public void save(SupplyOrder order) {
            values.put(order.getId(), order);
        }
    }

    private static final class InMemoryDeliveryRepository implements DeliveryRepository {

        private final Map<UUID, Delivery> values = new LinkedHashMap<>();

        @Override
        public Optional<Delivery> findById(UUID id) {
            return Optional.ofNullable(values.get(id));
        }

        @Override
        public Optional<Delivery> findBySupplyOrderId(UUID supplyOrderId) {
            return values.values().stream()
                    .filter(delivery -> delivery.getSupplyOrderId().equals(supplyOrderId))
                    .findFirst();
        }

        @Override
        public List<Delivery> findAll() {
            return new ArrayList<>(values.values());
        }

        @Override
        public void save(Delivery delivery) {
            values.put(delivery.getId(), delivery);
        }
    }
}
