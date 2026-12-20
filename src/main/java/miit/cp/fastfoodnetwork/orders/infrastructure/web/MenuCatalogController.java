package miit.cp.fastfoodnetwork.orders.infrastructure.web;

import java.util.List;
import miit.cp.fastfoodnetwork.orders.application.port.in.MenuCatalogUseCase;
import miit.cp.fastfoodnetwork.orders.infrastructure.web.dto.MenuDishResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/menu")
public class MenuCatalogController {

    private final MenuCatalogUseCase menuCatalogUseCase;

    public MenuCatalogController(MenuCatalogUseCase menuCatalogUseCase) {
        this.menuCatalogUseCase = menuCatalogUseCase;
    }

    @GetMapping("/dishes")
    public List<MenuDishResponse> dishes() {
        return menuCatalogUseCase.findAll().stream()
                .map(OrdersDtoMapper::toResponse)
                .toList();
    }
}
