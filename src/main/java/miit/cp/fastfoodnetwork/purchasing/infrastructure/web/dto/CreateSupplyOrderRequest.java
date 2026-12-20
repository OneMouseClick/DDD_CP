package miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateSupplyOrderRequest(@NotNull(message = "Поставщик обязателен") UUID supplierId) {
}
