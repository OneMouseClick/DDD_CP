package miit.cp.fastfoodnetwork.purchasing.application.command;

import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.domain.InspectionResult;

public record CheckProductsCommand(UUID deliveryId, InspectionResult result, String comment) {
}
