package miit.cp.fastfoodnetwork.orders.infrastructure.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import miit.cp.fastfoodnetwork.orders.application.model.MenuDish;
import miit.cp.fastfoodnetwork.orders.application.port.out.MenuCatalogPort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public class MenuCatalogRepositoryAdapter implements MenuCatalogPort {

    private final MenuDishJpaRepository repository;

    public MenuCatalogRepositoryAdapter(MenuDishJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<MenuDish> findDish(UUID dishId) {
        return repository.findById(dishId).map(MenuDishJpaEntity::toDomain);
    }

    @Override
    public List<MenuDish> findAll() {
        return repository.findAll().stream()
                .map(MenuDishJpaEntity::toDomain)
                .toList();
    }
}
