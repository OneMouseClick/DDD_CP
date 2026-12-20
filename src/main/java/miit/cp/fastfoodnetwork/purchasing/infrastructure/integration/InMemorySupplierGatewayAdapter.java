package miit.cp.fastfoodnetwork.purchasing.infrastructure.integration;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.SupplierGatewayPort;
import org.springframework.stereotype.Component;

@Component
public class InMemorySupplierGatewayAdapter implements SupplierGatewayPort {

    private final Set<UUID> sentOrders = ConcurrentHashMap.newKeySet();
    private final Set<UUID> requestedReturns = ConcurrentHashMap.newKeySet();

    @Override
    public void sendSupplyOrder(UUID supplyOrderId, UUID supplierId) {
        sentOrders.add(supplyOrderId);
    }

    @Override
    public void requestReturnPickup(UUID deliveryId, UUID supplierId) {
        requestedReturns.add(deliveryId);
    }
}
