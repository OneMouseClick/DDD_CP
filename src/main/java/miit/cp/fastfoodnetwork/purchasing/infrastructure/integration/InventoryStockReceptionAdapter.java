package miit.cp.fastfoodnetwork.purchasing.infrastructure.integration;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.application.command.ReceiveStockCommand;
import miit.cp.fastfoodnetwork.inventory.application.command.ReceiveStockLineCommand;
import miit.cp.fastfoodnetwork.inventory.application.port.in.InventoryUseCase;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.StockReceptionPort;
import org.springframework.stereotype.Component;

@Component
public class InventoryStockReceptionAdapter implements StockReceptionPort {

    private static final Map<UUID, BigDecimal> DEMO_THRESHOLDS = Map.of(
            UUID.fromString("20000000-0000-0000-0000-000000000001"), new BigDecimal("10.000"),
            UUID.fromString("20000000-0000-0000-0000-000000000002"), new BigDecimal("5.000"),
            UUID.fromString("20000000-0000-0000-0000-000000000003"), new BigDecimal("5.000"),
            UUID.fromString("20000000-0000-0000-0000-000000000004"), new BigDecimal("4.000"),
            UUID.fromString("20000000-0000-0000-0000-000000000005"), new BigDecimal("20.000"));

    private final InventoryUseCase inventoryUseCase;

    public InventoryStockReceptionAdapter(InventoryUseCase inventoryUseCase) {
        this.inventoryUseCase = inventoryUseCase;
    }

    @Override
    public UUID receive(StockReceptionRequest request) {
        inventoryUseCase.receive(new ReceiveStockCommand(
                request.receptionId(),
                request.deliveryId(),
                request.lines().stream()
                        .map(line -> new ReceiveStockLineCommand(
                                line.productId(),
                                line.productName(),
                                line.unit(),
                                line.quantity(),
                                line.expiryDate(),
                                demoThreshold(line.productId()),
                                line.idempotencyKey()))
                        .toList()));
        return request.receptionId();
    }

    public static BigDecimal demoThreshold(UUID productId) {
        return DEMO_THRESHOLDS.getOrDefault(productId, BigDecimal.ZERO);
    }
}
