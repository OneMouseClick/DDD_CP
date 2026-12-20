package miit.cp.fastfoodnetwork.inventory.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.domain.event.CriticalStockLevelReached;
import miit.cp.fastfoodnetwork.inventory.domain.event.StockConsumed;
import miit.cp.fastfoodnetwork.inventory.domain.event.StockReceived;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;
import miit.cp.fastfoodnetwork.shared.domain.RestaurantDate;

public final class StockItem {

    private final UUID productId;
    private final String productName;
    private final String unit;
    private final Quantity criticalThreshold;
    private final List<StockBatch> batches;
    private long version;

    public StockItem(
            UUID productId,
            String productName,
            String unit,
            Quantity criticalThreshold,
            List<StockBatch> batches,
            long version) {
        this.productId = required(productId, "Идентификатор продукта обязателен");
        this.productName = requiredText(productName, "Название продукта обязательно");
        this.unit = requiredText(unit, "Единица измерения обязательна");
        this.criticalThreshold = required(criticalThreshold, "Критический порог обязателен");
        this.batches = new ArrayList<>(batches == null ? List.of() : batches);
        if (version < 0) {
            throw new InvalidDataException("Версия запаса не может быть отрицательной");
        }
        this.version = version;
    }

    public static StockItem create(
            UUID productId, String productName, String unit, Quantity criticalThreshold) {
        return new StockItem(
                productId,
                productName,
                unit,
                criticalThreshold,
                List.of(),
                0L);
    }

    public Optional<StockBatch> receive(
            UUID receptionId,
            String sourceKey,
            LocalDate expiryDate,
            Quantity quantity,
            Instant now) {
        Optional<StockBatch> existing = batches.stream()
                .filter(batch -> batch.getSourceKey().equals(sourceKey))
                .findFirst();
        if (existing.isPresent()) {
            return Optional.empty();
        }
        StockBatch batch = StockBatch.create(
                productId, receptionId, sourceKey, expiryDate, quantity, now);
        batches.add(batch);
        version++;
        return Optional.of(batch);
    }

    public Consumption consume(Quantity quantity, LocalDate restaurantDate, Instant now) {
        if (!quantity.isPositive()) {
            throw new InvalidDataException("Расход должен быть положительным");
        }
        Quantity available = availableQuantity(restaurantDate);
        if (!available.greaterThanOrEqual(quantity)) {
            throw new InvalidStateException(
                    "Недостаточно пригодного запаса для расхода. Доступно: "
                            + available.value().toPlainString());
        }
        Quantity remaining = quantity;
        List<StockBatch> eligible = batches.stream()
                .filter(batch -> batch.isAvailableOn(restaurantDate))
                .sorted(BatchFefoComparator.INSTANCE)
                .toList();
        List<ConsumedBatch> consumed = new ArrayList<>();
        for (StockBatch batch : eligible) {
            if (!remaining.isPositive()) {
                break;
            }
            Quantity fromBatch = batch.getQuantity().value().compareTo(remaining.value()) >= 0
                    ? remaining
                    : batch.getQuantity();
            batch.consume(fromBatch, restaurantDate);
            consumed.add(new ConsumedBatch(batch.getId(), fromBatch));
            remaining = remaining.subtract(fromBatch);
        }
        version++;
        return new Consumption(new StockConsumed(productId, now), consumed);
    }

    public record Consumption(StockConsumed event, List<ConsumedBatch> batches) {
    }

    public record ConsumedBatch(UUID batchId, Quantity quantity) {
    }

    public List<ExpiredBatch> expireBatches(LocalDate restaurantDate, Instant now) {
        List<ExpiredBatch> expired = new ArrayList<>();
        for (StockBatch batch : batches) {
            Quantity writtenOff = batch.writeOffExpired(restaurantDate);
            if (writtenOff.isPositive()) {
                expired.add(new ExpiredBatch(batch.getId(), writtenOff));
            }
        }
        if (!expired.isEmpty()) {
            version++;
        }
        return expired;
    }

    public record ExpiredBatch(UUID batchId, Quantity quantity) {
    }

    public void applyInventoryCorrection(
            List<InventoryCountLine> countLines,
            long countedVersion,
            LocalDate restaurantDate) {
        if (version != countedVersion) {
            throw new InvalidStateException(
                    "Запас изменился после подсчёта. Требуется новый подсчёт");
        }
        Map<UUID, StockBatch> batchesById = new HashMap<>();
        for (StockBatch batch : batches) {
            batchesById.put(batch.getId(), batch);
        }
        for (InventoryCountLine line : countLines) {
            StockBatch batch = batchesById.get(line.batchId());
            if (batch == null) {
                throw new InvalidDataException("Партия не найдена в запасе продукта");
            }
            if (!batch.getProductId().equals(productId)) {
                throw new InvalidDataException("Партия относится к другому продукту");
            }
            batch.applyCount(line.countedQuantity(), restaurantDate);
        }
        version++;
    }

    public Quantity availableQuantity(LocalDate restaurantDate) {
        return batches.stream()
                .filter(batch -> batch.isAvailableOn(restaurantDate))
                .map(StockBatch::getQuantity)
                .reduce(Quantity.zero(), Quantity::add);
    }

    public Quantity totalQuantity() {
        return batches.stream()
                .map(StockBatch::getQuantity)
                .reduce(Quantity.zero(), Quantity::add);
    }

    public Optional<CriticalStockLevelReached> criticalEventIfCrossed(
            Quantity previousAvailable, LocalDate restaurantDate, Instant now) {
        Quantity currentAvailable = availableQuantity(restaurantDate);
        boolean crossedDown = previousAvailable.greaterThanOrEqual(criticalThreshold)
                && currentAvailable.value().compareTo(criticalThreshold.value()) < 0;
        if (!crossedDown) {
            return Optional.empty();
        }
        return Optional.of(new CriticalStockLevelReached(
                productId,
                productId,
                currentAvailable.value(),
                criticalThreshold.value(),
                now));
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

    public Quantity getCriticalThreshold() {
        return criticalThreshold;
    }

    public List<StockBatch> getBatches() {
        return List.copyOf(batches);
    }

    public long getVersion() {
        return version;
    }

    private enum BatchFefoComparator implements Comparator<StockBatch> {
        INSTANCE;

        @Override
        public int compare(StockBatch first, StockBatch second) {
            int expiryComparison = first.getExpiryDate().compareTo(second.getExpiryDate());
            if (expiryComparison != 0) {
                return expiryComparison;
            }
            return first.getReceivedAt().compareTo(second.getReceivedAt());
        }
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
