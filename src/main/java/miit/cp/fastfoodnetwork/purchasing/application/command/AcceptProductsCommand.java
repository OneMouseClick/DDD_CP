package miit.cp.fastfoodnetwork.purchasing.application.command;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

public record AcceptProductsCommand(UUID deliveryId, Map<UUID, LocalDate> expiryDates) {
}
