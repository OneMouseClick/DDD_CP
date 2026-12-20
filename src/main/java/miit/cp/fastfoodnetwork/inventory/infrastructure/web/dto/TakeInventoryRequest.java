package miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto;

import jakarta.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record TakeInventoryRequest(
        @NotEmpty(message = "Подсчитанные количества обязательны")
        Map<UUID, BigDecimal> countedQuantities) {
}
