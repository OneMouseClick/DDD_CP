package miit.cp.fastfoodnetwork.purchasing.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrder;

public interface SupplyOrderRepository {

    Optional<SupplyOrder> findById(UUID id);

    List<SupplyOrder> findAll();

    void save(SupplyOrder order);
}
