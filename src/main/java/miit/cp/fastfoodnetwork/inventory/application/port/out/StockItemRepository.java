package miit.cp.fastfoodnetwork.inventory.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.domain.StockItem;

public interface StockItemRepository {

    Optional<StockItem> findById(UUID productId);

    List<StockItem> findAll();

    void save(StockItem stockItem);
}
