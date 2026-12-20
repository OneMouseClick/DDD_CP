package miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ChangeSupplyOrderLineRequest(
        @NotNull(message = "Количество обязательно")
        @DecimalMin(value = "0.001", message = "Количество должно быть положительным")
        BigDecimal quantity) {
}
