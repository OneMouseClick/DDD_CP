package miit.cp.fastfoodnetwork.inventory.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import miit.cp.fastfoodnetwork.inventory.application.command.ConsumeStockCommand;
import miit.cp.fastfoodnetwork.inventory.application.command.ReceiveStockCommand;
import miit.cp.fastfoodnetwork.inventory.application.command.ReceiveStockLineCommand;
import miit.cp.fastfoodnetwork.inventory.application.command.TakeInventoryCommand;
import miit.cp.fastfoodnetwork.inventory.application.port.out.CriticalStockAlertRepository;
import miit.cp.fastfoodnetwork.inventory.application.port.out.InventoryCountRepository;
import miit.cp.fastfoodnetwork.inventory.application.port.out.StockItemRepository;
import miit.cp.fastfoodnetwork.inventory.application.port.out.StockMovementRepository;
import miit.cp.fastfoodnetwork.inventory.application.service.InventoryService;
import miit.cp.fastfoodnetwork.inventory.domain.CriticalStockAlert;
import miit.cp.fastfoodnetwork.inventory.domain.InventoryCount;
import miit.cp.fastfoodnetwork.inventory.domain.Quantity;
import miit.cp.fastfoodnetwork.inventory.domain.StockItem;
import miit.cp.fastfoodnetwork.inventory.domain.StockMovement;
import miit.cp.fastfoodnetwork.shared.application.RestaurantClock;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;
import org.junit.jupiter.api.Test;

class InventoryServiceTest {

    private static final UUID PRODUCT_ID =
            UUID.fromString("20000000-0000-0000-0000-000000000001");
    private static final Instant NOW = Instant.parse("2026-12-20T10:00:00Z");

    private final InMemoryStockItems stockItems = new InMemoryStockItems();
    private final InMemoryCounts counts = new InMemoryCounts();
    private final InMemoryMovements movements = new InMemoryMovements();
    private final InMemoryAlerts alerts = new InMemoryAlerts();
    private final RestaurantClock clock = () -> NOW;
    private final InventoryService service = new InventoryService(
            stockItems, counts, movements, alerts, clock);

    @Test
    void repeatedReceptionIsIdempotent() {
        ReceiveStockCommand command = receive(
                "delivery-1:line-1", "10", LocalDate.of(2026, 12, 31));

        service.receive(command);
        service.receive(command);

        assertDecimalEquals("10", service.getStock(PRODUCT_ID).availableQuantity());
        assertEquals(1, movements.values.size());
    }

    @Test
    void consumptionFollowsFefoAcrossBatches() {
        service.receive(receive("first", "3", LocalDate.of(2026, 12, 22)));
        service.receive(receive("second", "4", LocalDate.of(2026, 12, 30)));

        var result = service.consume(new ConsumeStockCommand(PRODUCT_ID, new BigDecimal("5")));

        assertDecimalEquals("2", result.availableQuantity());
        assertDecimalEquals("0", result.batches().get(0).getQuantity().value());
        assertDecimalEquals("2", result.batches().get(1).getQuantity().value());
    }

    @Test
    void consumptionAboveAvailableRejectsWithoutChanges() {
        service.receive(receive("first", "3", LocalDate.of(2026, 12, 30)));

        assertThrows(InvalidStateException.class, () -> service.consume(
                new ConsumeStockCommand(PRODUCT_ID, new BigDecimal("4"))));
        assertDecimalEquals("3", service.getStock(PRODUCT_ID).availableQuantity());
        assertTrueMovementsCount(1);
    }

    @Test
    void staleInventoryCannotBeAppliedAfterStockMovement() {
        service.receive(receive("first", "10", LocalDate.of(2026, 12, 30)));
        UUID batchId = service.getStock(PRODUCT_ID).batches().getFirst().getId();
        InventoryCount count = service.takeInventory(new TakeInventoryCommand(
                PRODUCT_ID, Map.of(batchId, new BigDecimal("8"))));
        service.consume(new ConsumeStockCommand(PRODUCT_ID, new BigDecimal("2")));

        assertThrows(InvalidStateException.class, () -> service.adjustInventory(count.getId()));
        assertDecimalEquals("8", service.getStock(PRODUCT_ID).availableQuantity());
    }

    @Test
    void currentInventoryAdjustsBatchAndCreatesMovement() {
        service.receive(receive("first", "10", LocalDate.of(2026, 12, 30)));
        UUID batchId = service.getStock(PRODUCT_ID).batches().getFirst().getId();
        InventoryCount count = service.takeInventory(new TakeInventoryCommand(
                PRODUCT_ID, Map.of(batchId, new BigDecimal("7"))));

        InventoryCount adjusted = service.adjustInventory(count.getId());

        assertEquals("ADJUSTED", adjusted.getStatus().name());
        assertDecimalEquals("7", service.getStock(PRODUCT_ID).availableQuantity());
        assertTrueMovementsCount(2);
    }

    @Test
    void criticalAlertAppearsWhenStockCrossesThreshold() {
        service.receive(receive("first", "12", LocalDate.of(2026, 12, 30)));

        service.consume(new ConsumeStockCommand(PRODUCT_ID, new BigDecimal("1")));
        service.consume(new ConsumeStockCommand(PRODUCT_ID, new BigDecimal("3")));

        assertEquals(1, alerts.values.size());
        assertDecimalEquals("8", alerts.values.getFirst().availableQuantity());
    }

    private ReceiveStockCommand receive(
            String sourceKey, String quantity, LocalDate expiryDate) {
        return new ReceiveStockCommand(
                UUID.randomUUID(),
                UUID.randomUUID(),
                List.of(new ReceiveStockLineCommand(
                        PRODUCT_ID,
                        "Мука пшеничная",
                        "кг",
                        new BigDecimal(quantity),
                        expiryDate,
                        new BigDecimal("10"),
                        sourceKey)));
    }

    private void assertTrueMovementsCount(int expected) {
        assertEquals(expected, movements.values.size());
    }

    private void assertDecimalEquals(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }

    private static final class InMemoryStockItems implements StockItemRepository {

        private final Map<UUID, StockItem> values = new LinkedHashMap<>();

        @Override
        public Optional<StockItem> findById(UUID productId) {
            return Optional.ofNullable(values.get(productId));
        }

        @Override
        public List<StockItem> findAll() {
            return new ArrayList<>(values.values());
        }

        @Override
        public void save(StockItem stockItem) {
            values.put(stockItem.getProductId(), stockItem);
        }
    }

    private static final class InMemoryCounts implements InventoryCountRepository {

        private final Map<UUID, InventoryCount> values = new LinkedHashMap<>();

        @Override
        public Optional<InventoryCount> findById(UUID id) {
            return Optional.ofNullable(values.get(id));
        }

        @Override
        public List<InventoryCount> findByProductId(UUID productId) {
            return values.values().stream()
                    .filter(count -> count.getProductId().equals(productId))
                    .toList();
        }

        @Override
        public List<InventoryCount> findAll() {
            return new ArrayList<>(values.values());
        }

        @Override
        public void save(InventoryCount inventoryCount) {
            values.put(inventoryCount.getId(), inventoryCount);
        }
    }

    private static final class InMemoryMovements implements StockMovementRepository {

        private final List<StockMovement> values = new ArrayList<>();

        @Override
        public void save(StockMovement movement) {
            values.add(movement);
        }

        @Override
        public List<StockMovement> findByProductId(UUID productId) {
            return values.stream()
                    .filter(movement -> movement.productId().equals(productId))
                    .toList();
        }
    }

    private static final class InMemoryAlerts implements CriticalStockAlertRepository {

        private final List<CriticalStockAlert> values = new ArrayList<>();

        @Override
        public void save(CriticalStockAlert alert) {
            values.add(alert);
        }

        @Override
        public List<CriticalStockAlert> findAll() {
            return List.copyOf(values);
        }
    }
}
