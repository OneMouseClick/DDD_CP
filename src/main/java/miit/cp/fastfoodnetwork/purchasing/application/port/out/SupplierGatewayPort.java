package miit.cp.fastfoodnetwork.purchasing.application.port.out;

import java.util.UUID;

public interface SupplierGatewayPort {

    void sendSupplyOrder(UUID supplyOrderId, UUID supplierId);

    void requestReturnPickup(UUID deliveryId, UUID supplierId);
}
