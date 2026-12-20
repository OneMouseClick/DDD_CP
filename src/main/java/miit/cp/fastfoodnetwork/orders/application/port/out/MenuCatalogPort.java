package miit.cp.fastfoodnetwork.orders.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.orders.application.model.MenuDish;

public interface MenuCatalogPort {

    Optional<MenuDish> findDish(UUID dishId);

    List<MenuDish> findAll();
}
