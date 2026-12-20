package miit.cp.fastfoodnetwork.inventory.domain;

import java.util.UUID;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;

public record InventoryCountLine(UUID batchId, Quantity countedQuantity) {

    public InventoryCountLine {
        if (batchId == null) {
            throw new InvalidDataException("Идентификатор партии обязателен");
        }
        if (countedQuantity == null) {
            throw new InvalidDataException("Подсчитанное количество обязательно");
        }
    }
}
