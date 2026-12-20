package miit.cp.fastfoodnetwork.purchasing.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.application.command.AddSupplyOrderLineCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.CreateSupplyOrderCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.RegisterSupplierResponseCommand;
import miit.cp.fastfoodnetwork.purchasing.application.model.ProductInfo;
import miit.cp.fastfoodnetwork.purchasing.application.model.SupplierInfo;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.DeliveryRepository;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.ReferenceDataPort;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.SupplierGatewayPort;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.SupplyOrderRepository;
import miit.cp.fastfoodnetwork.purchasing.application.service.SupplyOrderService;
import miit.cp.fastfoodnetwork.purchasing.domain.Delivery;
import miit.cp.fastfoodnetwork.purchasing.domain.DeliveryStatus;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplierDecision;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrder;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrderStatus;
import miit.cp.fastfoodnetwork.shared.application.RestaurantClock;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;
import org.junit.jupiter.api.Test;

class SupplyOrderServiceTest {

    private static final UUID SUPPLIER_ID = UUID.randomUUID();
    private static final UUID PRODUCT_ID = UUID.randomUUID();

    private final InMemorySupplyOrderRepository orders = new InMemorySupplyOrderRepository();
    private final InMemoryDeliveryRepository deliveries = new InMemoryDeliveryRepository();
    private final CountingSupplierGateway gateway = new CountingSupplierGateway();
    private final RestaurantClock clock = () -> Instant.parse("2026-12-20T10:00:00Z");
    private final SupplyOrderService service = new SupplyOrderService(
            orders,
            deliveries,
            new StaticReferenceData(),
            gateway,
            clock);

    @Test
    void sendingNonEmptyOrderCreatesExpectedDelivery() {
        SupplyOrder order = service.createDraft(new CreateSupplyOrderCommand(SUPPLIER_ID));
        service.addLine(new AddSupplyOrderLineCommand(
                order.getId(), PRODUCT_ID, new BigDecimal("10")));

        SupplyOrder sent = service.send(order.getId());

        assertEquals(SupplyOrderStatus.SENT, sent.getStatus());
        assertEquals(1, gateway.sentOrders);
        Delivery delivery = deliveries.findBySupplyOrderId(order.getId()).orElseThrow();
        assertEquals(DeliveryStatus.EXPECTED, delivery.getStatus());
        assertEquals(1, delivery.getLines().size());
    }

    @Test
    void emptyOrderIsNotSentAndDeliveryIsNotCreated() {
        SupplyOrder order = service.createDraft(new CreateSupplyOrderCommand(SUPPLIER_ID));

        assertThrows(InvalidStateException.class, () -> service.send(order.getId()));
        assertEquals(0, gateway.sentOrders);
        assertEquals(0, deliveries.findAll().size());
    }

    @Test
    void supplierRejectionCancelsExpectedDelivery() {
        SupplyOrder order = service.createDraft(new CreateSupplyOrderCommand(SUPPLIER_ID));
        service.addLine(new AddSupplyOrderLineCommand(
                order.getId(), PRODUCT_ID, new BigDecimal("5")));
        service.send(order.getId());

        SupplyOrder rejected = service.registerSupplierResponse(
                new RegisterSupplierResponseCommand(
                        order.getId(), SupplierDecision.REJECTED, "Нет на складе"));

        assertEquals(SupplyOrderStatus.REJECTED, rejected.getStatus());
        assertEquals(
                DeliveryStatus.CANCELLED,
                deliveries.findBySupplyOrderId(order.getId()).orElseThrow().getStatus());
    }

    private static final class StaticReferenceData implements ReferenceDataPort {

        @Override
        public Optional<SupplierInfo> findSupplier(UUID id) {
            return SUPPLIER_ID.equals(id)
                    ? Optional.of(new SupplierInfo(SUPPLIER_ID, "Поставщик"))
                    : Optional.empty();
        }

        @Override
        public Optional<ProductInfo> findProduct(UUID id) {
            return PRODUCT_ID.equals(id)
                    ? Optional.of(new ProductInfo(PRODUCT_ID, "Мука", "кг"))
                    : Optional.empty();
        }

        @Override
        public List<SupplierInfo> findAllSuppliers() {
            return List.of(new SupplierInfo(SUPPLIER_ID, "Поставщик"));
        }

        @Override
        public List<ProductInfo> findAllProducts() {
            return List.of(new ProductInfo(PRODUCT_ID, "Мука", "кг"));
        }
    }

    private static final class CountingSupplierGateway implements SupplierGatewayPort {

        private int sentOrders;
        private int returnPickups;

        @Override
        public void sendSupplyOrder(UUID supplyOrderId, UUID supplierId) {
            sentOrders++;
        }

        @Override
        public void requestReturnPickup(UUID deliveryId, UUID supplierId) {
            returnPickups++;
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
