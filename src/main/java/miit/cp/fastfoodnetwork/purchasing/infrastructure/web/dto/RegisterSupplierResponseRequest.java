package miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplierDecision;

public record RegisterSupplierResponseRequest(
        @NotNull(message = "Решение поставщика обязательно") SupplierDecision decision,
        String comment) {
}
