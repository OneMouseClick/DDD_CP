package miit.cp.fastfoodnetwork.purchasing.infrastructure.integration;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.StockReceptionPort;
import org.springframework.stereotype.Component;

@Component
public class InMemoryStockReceptionAdapter implements StockReceptionPort {

    private final Map<UUID, UUID> receptionsByDelivery = new ConcurrentHashMap<>();

    @Override
    public UUID receive(StockReceptionRequest request) {
        return receptionsByDelivery.computeIfAbsent(
                request.deliveryId(), ignored -> request.receptionId());
    }
}
