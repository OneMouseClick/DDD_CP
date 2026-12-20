package miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto;

import jakarta.validation.constraints.NotEmpty;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

public record AcceptProductsRequest(
        @NotEmpty(message = "Сроки годности строк поставки обязательны")
        Map<UUID, LocalDate> expiryDates) {
}
