package miit.cp.fastfoodnetwork.purchasing.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.domain.Delivery;

public interface DeliveryRepository {

    Optional<Delivery> findById(UUID id);

    Optional<Delivery> findBySupplyOrderId(UUID supplyOrderId);

    List<Delivery> findAll();

    void save(Delivery delivery);
}
