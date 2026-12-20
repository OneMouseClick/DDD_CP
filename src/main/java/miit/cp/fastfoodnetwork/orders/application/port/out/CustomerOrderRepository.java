package miit.cp.fastfoodnetwork.orders.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.orders.domain.CustomerOrder;

public interface CustomerOrderRepository {

    Optional<CustomerOrder> findById(UUID id);

    List<CustomerOrder> findAll();

    void save(CustomerOrder order);
}
