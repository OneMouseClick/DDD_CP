package miit.cp.fastfoodnetwork.orders.application.service;

import java.util.List;
import miit.cp.fastfoodnetwork.orders.application.model.MenuDish;
import miit.cp.fastfoodnetwork.orders.application.port.in.MenuCatalogUseCase;
import miit.cp.fastfoodnetwork.orders.application.port.out.MenuCatalogPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MenuCatalogService implements MenuCatalogUseCase {

    private final MenuCatalogPort menuCatalogPort;

    public MenuCatalogService(MenuCatalogPort menuCatalogPort) {
        this.menuCatalogPort = menuCatalogPort;
    }

    @Override
    public List<MenuDish> findAll() {
        return menuCatalogPort.findAll();
    }
}
