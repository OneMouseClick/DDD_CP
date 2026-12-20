package miit.cp.fastfoodnetwork.purchasing.application.command;

import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplierDecision;

public record RegisterSupplierResponseCommand(
        UUID supplyOrderId, SupplierDecision decision, String comment) {
}
