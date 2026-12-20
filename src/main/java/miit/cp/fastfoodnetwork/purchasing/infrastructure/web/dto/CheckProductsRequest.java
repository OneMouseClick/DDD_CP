package miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;
import miit.cp.fastfoodnetwork.purchasing.domain.InspectionResult;

public record CheckProductsRequest(
        @NotNull(message = "Результат проверки обязателен") InspectionResult result,
        String comment) {
}
