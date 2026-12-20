package miit.cp.fastfoodnetwork.inventory.application.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.application.command.ConsumeStockCommand;
import miit.cp.fastfoodnetwork.inventory.application.command.ReceiveStockCommand;
import miit.cp.fastfoodnetwork.inventory.application.command.ReceiveStockLineCommand;
import miit.cp.fastfoodnetwork.inventory.application.command.TakeInventoryCommand;
import miit.cp.fastfoodnetwork.inventory.application.model.StockItemView;
import miit.cp.fastfoodnetwork.inventory.application.port.in.InventoryUseCase;
import miit.cp.fastfoodnetwork.inventory.application.port.out.CriticalStockAlertRepository;
import miit.cp.fastfoodnetwork.inventory.application.port.out.InventoryCountRepository;
import miit.cp.fastfoodnetwork.inventory.application.port.out.StockItemRepository;
import miit.cp.fastfoodnetwork.inventory.application.port.out.StockMovementRepository;
import miit.cp.fastfoodnetwork.inventory.domain.CriticalStockAlert;
import miit.cp.fastfoodnetwork.inventory.domain.InventoryCount;
import miit.cp.fastfoodnetwork.inventory.domain.InventoryCountLine;
import miit.cp.fastfoodnetwork.inventory.domain.MovementType;
import miit.cp.fastfoodnetwork.inventory.domain.Quantity;
import miit.cp.fastfoodnetwork.inventory.domain.StockBatch;
import miit.cp.fastfoodnetwork.inventory.domain.StockItem;
import miit.cp.fastfoodnetwork.inventory.domain.StockMovement;
import miit.cp.fastfoodnetwork.shared.application.RestaurantClock;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;
import miit.cp.fastfoodnetwork.shared.domain.NotFoundException;
import miit.cp.fastfoodnetwork.shared.domain.RestaurantDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InventoryService implements InventoryUseCase {

    private final StockItemRepository stockItemRepository;
    private final InventoryCountRepository inventoryCountRepository;
    private final StockMovementRepository stockMovementRepository;
    private final CriticalStockAlertRepository criticalStockAlertRepository;
    private final RestaurantClock clock;

    public InventoryService(
            StockItemRepository stockItemRepository,
            InventoryCountRepository inventoryCountRepository,
            StockMovementRepository stockMovementRepository,
            CriticalStockAlertRepository criticalStockAlertRepository,
            RestaurantClock clock) {
        this.stockItemRepository = stockItemRepository;
        this.inventoryCountRepository = inventoryCountRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.criticalStockAlertRepository = criticalStockAlertRepository;
        this.clock = clock;
    }

    @Override
    public UUID receive(ReceiveStockCommand command) {
        if (command == null || command.receptionId() == null) {
            throw new InvalidDataException("Идентификатор оприходования обязателен");
        }
        if (command.lines() == null || command.lines().isEmpty()) {
            throw new InvalidDataException("Оприходование должно содержать строки");
        }
        Instant now = clock.now();
        for (ReceiveStockLineCommand line : command.lines()) {
            StockItem item = stockItemRepository.findById(line.productId())
                    .orElseGet(() -> StockItem.create(
                            line.productId(),
                            line.productName(),
                            line.unit(),
                            Quantity.of(line.criticalThreshold() == null
                                    ? BigDecimal.ZERO
                                    : line.criticalThreshold())));
            var batch = item.receive(
                    command.receptionId(),
                    line.sourceKey(),
                    line.expiryDate(),
                    Quantity.positive(line.quantity()),
                    now);
            batch.ifPresent(received -> stockMovementRepository.save(new StockMovement(
                    UUID.randomUUID(),
                    line.productId(),
                    received.getId(),
                    MovementType.RECEIPT,
                    received.getQuantity(),
                    "delivery:" + command.deliveryId(),
                    now)));
            stockItemRepository.save(item);
        }
        return command.receptionId();
    }

    @Override
    public StockItemView consume(ConsumeStockCommand command) {
        StockItem item = loadStock(command.productId());
        Quantity requested = Quantity.positive(command.quantity());
        LocalDate restaurantDate = RestaurantDate.today(clock.now());
        Quantity previousAvailable = item.availableQuantity(restaurantDate);
        StockItem.Consumption consumption = item.consume(requested, restaurantDate, clock.now());
        stockItemRepository.save(item);
        for (StockItem.ConsumedBatch batch : consumption.batches()) {
            stockMovementRepository.save(new StockMovement(
                    UUID.randomUUID(),
                    item.getProductId(),
                    batch.batchId(),
                    MovementType.CONSUME,
                    batch.quantity(),
                    "manual-consumption",
                    clock.now()));
        }
        saveCriticalAlertIfCrossed(item, previousAvailable, restaurantDate);
        return view(item);
    }

    @Override
    public StockItemView writeOffExpired(UUID productId) {
        StockItem item = loadStock(productId);
        writeOffExpiredInternal(item);
        return view(item);
    }

    @Override
    public List<StockItemView> writeOffAllExpired() {
        List<StockItem> items = stockItemRepository.findAll();
        List<StockItemView> result = new ArrayList<>();
        for (StockItem item : items) {
            writeOffExpiredInternal(item);
            result.add(view(item));
        }
        return result;
    }

    @Override
    public InventoryCount takeInventory(TakeInventoryCommand command) {
        StockItem item = loadStock(command.productId());
        if (command.countedQuantities() == null || command.countedQuantities().isEmpty()) {
            throw new InvalidDataException("Для инвентаризации нужен подсчёт хотя бы одной партии");
        }
        List<InventoryCountLine> lines = command.countedQuantities().entrySet().stream()
                .map(entry -> new InventoryCountLine(
                        entry.getKey(), Quantity.of(entry.getValue())))
                .toList();
        InventoryCount count = InventoryCount.take(
                item.getProductId(), item.getVersion(), lines, clock.now());
        inventoryCountRepository.save(count);
        return count;
    }

    @Override
    public InventoryCount adjustInventory(UUID inventoryCountId) {
        InventoryCount count = inventoryCountRepository.findById(inventoryCountId)
                .orElseThrow(() -> new NotFoundException("Инвентаризация не найдена"));
        StockItem item = loadStock(count.getProductId());
        LocalDate restaurantDate = RestaurantDate.today(clock.now());
        Quantity previousAvailable = item.availableQuantity(restaurantDate);
        count.adjust(item, clock.now());
        inventoryCountRepository.save(count);
        stockItemRepository.save(item);
        for (InventoryCountLine line : count.getLines()) {
            stockMovementRepository.save(new StockMovement(
                    UUID.randomUUID(),
                    item.getProductId(),
                    line.batchId(),
                    MovementType.INVENTORY_ADJUSTMENT,
                    line.countedQuantity(),
                    "inventory-count:" + count.getId(),
                    clock.now()));
        }
        saveCriticalAlertIfCrossed(item, previousAvailable, restaurantDate);
        return count;
    }

    @Override
    @Transactional(readOnly = true)
    public StockItemView getStock(UUID productId) {
        return view(loadStock(productId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockItemView> findAllStock() {
        return stockItemRepository.findAll().stream()
                .map(this::view)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMovement> findMovements(UUID productId) {
        if (productId == null) {
            throw new InvalidDataException("Идентификатор продукта обязателен");
        }
        return stockMovementRepository.findByProductId(productId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryCount> findInventoryCounts(UUID productId) {
        if (productId == null) {
            throw new InvalidDataException("Идентификатор продукта обязателен");
        }
        return inventoryCountRepository.findByProductId(productId);
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryCount getInventoryCount(UUID inventoryCountId) {
        return inventoryCountRepository.findById(inventoryCountId)
                .orElseThrow(() -> new NotFoundException("Инвентаризация не найдена"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CriticalStockAlert> findCriticalAlerts() {
        return criticalStockAlertRepository.findAll();
    }

    private void writeOffExpiredInternal(StockItem item) {
        Instant now = clock.now();
        LocalDate restaurantDate = RestaurantDate.today(now);
        Quantity previousAvailable = item.totalQuantity();
        List<StockItem.ExpiredBatch> expired = item.expireBatches(restaurantDate, now);
        if (expired.isEmpty()) {
            return;
        }
        stockItemRepository.save(item);
        for (StockItem.ExpiredBatch batch : expired) {
            stockMovementRepository.save(new StockMovement(
                    UUID.randomUUID(),
                    item.getProductId(),
                    batch.batchId(),
                    MovementType.EXPIRY_WRITE_OFF,
                    batch.quantity(),
                    "expired-on:" + restaurantDate,
                    now));
        }
        saveCriticalAlertIfCrossed(item, previousAvailable, restaurantDate);
    }

    private void saveCriticalAlertIfCrossed(
            StockItem item, Quantity previousAvailable, LocalDate restaurantDate) {
        item.criticalEventIfCrossed(previousAvailable, restaurantDate, clock.now())
                .ifPresent(event -> criticalStockAlertRepository.save(new CriticalStockAlert(
                        UUID.randomUUID(),
                        event.productId(),
                        event.availableQuantity(),
                        event.threshold(),
                        event.occurredAt())));
    }

    private StockItem loadStock(UUID productId) {
        if (productId == null) {
            throw new InvalidDataException("Идентификатор продукта обязателен");
        }
        return stockItemRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Запас продукта не найден"));
    }

    private StockItemView view(StockItem item) {
        LocalDate today = RestaurantDate.today(clock.now());
        return new StockItemView(
                item.getProductId(),
                item.getProductName(),
                item.getUnit(),
                item.getCriticalThreshold().value(),
                item.availableQuantity(today).value(),
                item.getVersion(),
                item.getBatches());
    }
}
