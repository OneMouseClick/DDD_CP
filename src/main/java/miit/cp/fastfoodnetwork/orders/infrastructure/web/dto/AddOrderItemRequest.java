package miit.cp.fastfoodnetwork.orders.infrastructure.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record AddOrderItemRequest(
        @NotNull(message = "Блюдо обязательно") UUID dishId,
        @Min(value = 1, message = "Количество должно быть положительным") int quantity) {
}
