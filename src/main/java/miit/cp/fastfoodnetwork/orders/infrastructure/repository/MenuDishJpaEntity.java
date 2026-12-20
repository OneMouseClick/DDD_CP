package miit.cp.fastfoodnetwork.orders.infrastructure.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;
import miit.cp.fastfoodnetwork.orders.application.model.MenuDish;

@Entity
@Table(name = "orders_menu_dish")
public class MenuDishJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private boolean available;

    protected MenuDishJpaEntity() {
    }

    MenuDish toDomain() {
        return new MenuDish(id, name, price, available);
    }
}
