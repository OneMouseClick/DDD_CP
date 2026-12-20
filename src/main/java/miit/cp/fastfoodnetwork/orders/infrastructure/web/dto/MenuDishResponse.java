package miit.cp.fastfoodnetwork.orders.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record MenuDishResponse(UUID id, String name, BigDecimal price, boolean available) {
}
