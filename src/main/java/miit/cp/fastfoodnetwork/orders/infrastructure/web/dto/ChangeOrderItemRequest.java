package miit.cp.fastfoodnetwork.orders.infrastructure.web.dto;

import jakarta.validation.constraints.Min;

public record ChangeOrderItemRequest(
        @Min(value = 1, message = "Количество должно быть положительным") int quantity) {
}
