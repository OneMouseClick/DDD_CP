package miit.cp.fastfoodnetwork.orders.application.port.in;

import java.util.List;
import miit.cp.fastfoodnetwork.orders.application.model.MenuDish;

public interface MenuCatalogUseCase {

    List<MenuDish> findAll();
}
