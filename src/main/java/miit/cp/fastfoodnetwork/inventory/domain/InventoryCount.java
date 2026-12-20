package miit.cp.fastfoodnetwork.inventory.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.domain.event.InventoryAdjusted;
import miit.cp.fastfoodnetwork.inventory.domain.event.InventoryTaken;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;

public final class InventoryCount {

    private final UUID id;
    private final UUID productId;
    private final long stockVersion;
    private final List<InventoryCountLine> lines;
    private final Instant takenAt;
    private InventoryCountStatus status;
    private Instant adjustedAt;

    public InventoryCount(
            UUID id,
            UUID productId,
            long stockVersion,
            List<InventoryCountLine> lines,
            Instant takenAt,
            InventoryCountStatus status,
            Instant adjustedAt) {
        this.id = required(id, "Идентификатор инвентаризации обязателен");
        this.productId = required(productId, "Идентификатор продукта обязателен");
        this.stockVersion = stockVersion;
        this.lines = lines == null ? List.of() : List.copyOf(lines);
        this.takenAt = required(takenAt, "Время подсчёта обязательно");
        this.status = required(status, "Статус инвентаризации обязателен");
        this.adjustedAt = adjustedAt;
    }

    public static InventoryCount take(
            UUID productId,
            long stockVersion,
            List<InventoryCountLine> lines,
            Instant now) {
        if (lines == null || lines.isEmpty()) {
            throw new InvalidDataException("Инвентаризация должна содержать строки подсчёта");
        }
        return new InventoryCount(
                UUID.randomUUID(),
                productId,
                stockVersion,
                lines,
                now,
                InventoryCountStatus.TAKEN,
                null);
    }

    public InventoryAdjusted adjust(StockItem item, Instant now) {
        if (status != InventoryCountStatus.TAKEN) {
            throw new InvalidStateException("Инвентаризация уже применена");
        }
        item.applyInventoryCorrection(
                lines, stockVersion, miit.cp.fastfoodnetwork.shared.domain.RestaurantDate.today(now));
        status = InventoryCountStatus.ADJUSTED;
        adjustedAt = required(now, "Время корректировки обязательно");
        return new InventoryAdjusted(id, id, adjustedAt);
    }

    public InventoryTaken takenEvent() {
        return new InventoryTaken(productId, id, takenAt);
    }

    public UUID getId() {
        return id;
    }

    public UUID getProductId() {
        return productId;
    }

    public long getStockVersion() {
        return stockVersion;
    }

    public List<InventoryCountLine> getLines() {
        return lines;
    }

    public Instant getTakenAt() {
        return takenAt;
    }

    public InventoryCountStatus getStatus() {
        return status;
    }

    public Instant getAdjustedAt() {
        return adjustedAt;
    }

    private static <T> T required(T value, String message) {
        if (value == null) {
            throw new InvalidDataException(message);
        }
        return value;
    }
}
