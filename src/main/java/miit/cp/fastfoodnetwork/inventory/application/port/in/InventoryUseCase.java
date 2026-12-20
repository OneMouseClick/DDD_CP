package miit.cp.fastfoodnetwork.inventory.application.port.in;

import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.application.command.ConsumeStockCommand;
import miit.cp.fastfoodnetwork.inventory.application.command.ReceiveStockCommand;
import miit.cp.fastfoodnetwork.inventory.application.command.TakeInventoryCommand;
import miit.cp.fastfoodnetwork.inventory.application.model.StockItemView;
import miit.cp.fastfoodnetwork.inventory.domain.CriticalStockAlert;
import miit.cp.fastfoodnetwork.inventory.domain.InventoryCount;
import miit.cp.fastfoodnetwork.inventory.domain.StockMovement;

public interface InventoryUseCase {

    UUID receive(ReceiveStockCommand command);

    StockItemView consume(ConsumeStockCommand command);

    StockItemView writeOffExpired(UUID productId);

    List<StockItemView> writeOffAllExpired();

    InventoryCount takeInventory(TakeInventoryCommand command);

    InventoryCount adjustInventory(UUID inventoryCountId);

    StockItemView getStock(UUID productId);

    List<StockItemView> findAllStock();

    List<StockMovement> findMovements(UUID productId);

    List<InventoryCount> findInventoryCounts(UUID productId);

    InventoryCount getInventoryCount(UUID inventoryCountId);

    List<CriticalStockAlert> findCriticalAlerts();
}
