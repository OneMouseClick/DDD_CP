package miit.cp.fastfoodnetwork.inventory.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;
import org.junit.jupiter.api.Test;

class StockItemTest {

    private static final UUID PRODUCT_ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-12-20T10:00:00Z");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 20);

    @Test
    void consumeUsesEarliestExpiryFirstAndLeavesRemainderInSecondBatch() {
        StockItem item = itemWithTwoBatches();

        item.consume(quantity("5"), TODAY, NOW);

        assertEquals(quantity("0"), item.getBatches().get(0).getQuantity());
        assertEquals(quantity("2"), item.getBatches().get(1).getQuantity());
        assertEquals(BatchStatus.DEPLETED, item.getBatches().get(0).getStatus());
    }

    @Test
    void consumeOverAvailableRejectsWithoutPartialChange() {
        StockItem item = itemWithTwoBatches();

        assertThrows(InvalidStateException.class,
                () -> item.consume(quantity("8"), TODAY, NOW));

        assertEquals(quantity("3"), item.getBatches().get(0).getQuantity());
        assertEquals(quantity("4"), item.getBatches().get(1).getQuantity());
    }

    @Test
    void expiredBatchIsExcludedFromAvailableStockAndConsumption() {
        StockItem item = StockItem.create(
                PRODUCT_ID, "Мука", "кг", quantity("1"));
        item.receive(UUID.randomUUID(), "expired", TODAY.minusDays(1), quantity("3"), NOW);
        item.receive(UUID.randomUUID(), "fresh", TODAY.plusDays(1), quantity("4"), NOW);

        assertEquals(quantity("4"), item.availableQuantity(TODAY));
        item.consume(quantity("4"), TODAY, NOW);
        assertEquals(quantity("0"), item.availableQuantity(TODAY));
        assertEquals(quantity("3"), item.getBatches().get(0).getQuantity());
    }

    @Test
    void expiryDateIsInclusiveAndWriteOffClearsExpiredBatch() {
        StockItem item = StockItem.create(
                PRODUCT_ID, "Мука", "кг", quantity("1"));
        item.receive(UUID.randomUUID(), "today", TODAY, quantity("3"), NOW);
        assertEquals(quantity("3"), item.availableQuantity(TODAY));

        List<StockItem.ExpiredBatch> writtenOff = item.expireBatches(TODAY, NOW);
        assertTrue(writtenOff.isEmpty());
        assertEquals(quantity("3"), item.availableQuantity(TODAY));

        List<StockItem.ExpiredBatch> nextDay = item.expireBatches(TODAY.plusDays(1), NOW);
        assertEquals(1, nextDay.size());
        assertEquals(quantity("3"), nextDay.getFirst().quantity());
        assertEquals(quantity("0"), item.availableQuantity(TODAY.plusDays(1)));
    }

    @Test
    void inventoryAdjustmentRequiresCurrentStockVersion() {
        StockItem item = StockItem.create(
                PRODUCT_ID, "Мука", "кг", quantity("1"));
        StockBatch batch = item.receive(
                UUID.randomUUID(), "source", TODAY.plusDays(5), quantity("10"), NOW).orElseThrow();
        long versionAtCount = item.getVersion();

        item.consume(quantity("2"), TODAY, NOW);

        assertThrows(InvalidStateException.class, () -> item.applyInventoryCorrection(
                List.of(new InventoryCountLine(batch.getId(), quantity("7"))),
                versionAtCount,
                TODAY));
        assertEquals(quantity("8"), batch.getQuantity());
        item.applyInventoryCorrection(
                List.of(new InventoryCountLine(batch.getId(), quantity("7"))),
                item.getVersion(),
                TODAY);
        assertEquals(quantity("7"), batch.getQuantity());
        assertTrue(item.getVersion() > versionAtCount);
    }

    @Test
    void duplicateReceiptSourceKeyIsIgnored() {
        StockItem item = StockItem.create(
                PRODUCT_ID, "Мука", "кг", quantity("1"));
        var first = item.receive(
                UUID.randomUUID(), "delivery:line", TODAY.plusDays(5), quantity("3"), NOW);
        var second = item.receive(
                UUID.randomUUID(), "delivery:line", TODAY.plusDays(5), quantity("3"), NOW);

        assertTrue(first.isPresent());
        assertFalse(second.isPresent());
        assertEquals(quantity("3"), item.availableQuantity(TODAY));
    }

    @Test
    void criticalEventIsEmittedOnlyWhenCrossingDownwards() {
        StockItem item = StockItem.create(
                PRODUCT_ID, "Мука", "кг", quantity("5"));
        item.receive(UUID.randomUUID(), "source", TODAY.plusDays(5), quantity("10"), NOW);

        Quantity before = item.availableQuantity(TODAY);
        item.consume(quantity("6"), TODAY, NOW);
        var event = item.criticalEventIfCrossed(before, TODAY, NOW);

        assertTrue(event.isPresent());
        assertEquals(quantity("4").value(), event.get().availableQuantity());
        var afterCross = item.criticalEventIfCrossed(
                item.availableQuantity(TODAY), TODAY, NOW);
        assertTrue(afterCross.isEmpty());
    }

    @Test
    void quantityMustBeNonNegativeForStock() {
        assertThrows(InvalidDataException.class, () -> Quantity.of(new BigDecimal("-1")));
        assertThrows(InvalidDataException.class, () -> Quantity.positive(BigDecimal.ZERO));
    }

    private StockItem itemWithTwoBatches() {
        StockItem item = StockItem.create(
                PRODUCT_ID, "Мука", "кг", quantity("1"));
        item.receive(UUID.randomUUID(), "first", TODAY.plusDays(2), quantity("3"), NOW);
        item.receive(UUID.randomUUID(), "second", TODAY.plusDays(10), quantity("4"), NOW);
        return item;
    }

    private Quantity quantity(String value) {
        return Quantity.of(new BigDecimal(value));
    }
}
