package miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ConsumeStockRequest(
        @NotNull(message = "Количество обязательно")
        @DecimalMin(value = "0.001", message = "Количество должно быть положительным")
        BigDecimal quantity) {
}
