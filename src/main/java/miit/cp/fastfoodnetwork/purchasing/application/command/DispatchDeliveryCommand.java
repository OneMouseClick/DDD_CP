package miit.cp.fastfoodnetwork.purchasing.application.command;

import java.util.UUID;

public record DispatchDeliveryCommand(UUID deliveryId, String externalReference) {
}
