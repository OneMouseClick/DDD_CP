package miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public record RejectProductsRequest(
        @NotBlank(message = "Причина отклонения обязательна") String reason) {
}
