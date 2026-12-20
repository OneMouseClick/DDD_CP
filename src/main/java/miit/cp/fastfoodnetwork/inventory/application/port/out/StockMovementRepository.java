package miit.cp.fastfoodnetwork.inventory.application.port.out;

import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.domain.StockMovement;

public interface StockMovementRepository {

    void save(StockMovement movement);

    List<StockMovement> findByProductId(UUID productId);
}
