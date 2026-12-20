package miit.cp.fastfoodnetwork.orders.application.model;

import java.math.BigDecimal;
import java.util.UUID;

public record MenuDish(UUID id, String name, BigDecimal price, boolean available) {
}
