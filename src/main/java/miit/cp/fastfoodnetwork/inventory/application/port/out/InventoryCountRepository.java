package miit.cp.fastfoodnetwork.inventory.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.domain.InventoryCount;

public interface InventoryCountRepository {

    Optional<InventoryCount> findById(UUID id);

    List<InventoryCount> findByProductId(UUID productId);

    List<InventoryCount> findAll();

    void save(InventoryCount inventoryCount);
}
