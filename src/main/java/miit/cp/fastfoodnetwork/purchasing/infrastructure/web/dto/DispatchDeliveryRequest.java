package miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public record DispatchDeliveryRequest(
        @NotBlank(message = "Ссылка на отгрузку обязательна") String externalReference) {
}
