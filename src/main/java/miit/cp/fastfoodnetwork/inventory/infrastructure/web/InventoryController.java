package miit.cp.fastfoodnetwork.inventory.infrastructure.web;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.application.command.ConsumeStockCommand;
import miit.cp.fastfoodnetwork.inventory.application.command.TakeInventoryCommand;
import miit.cp.fastfoodnetwork.inventory.application.port.in.InventoryUseCase;
import miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto.ConsumeStockRequest;
import miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto.CriticalStockAlertResponse;
import miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto.InventoryCountResponse;
import miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto.StockItemResponse;
import miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto.StockMovementResponse;
import miit.cp.fastfoodnetwork.inventory.infrastructure.web.dto.TakeInventoryRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryUseCase inventoryUseCase;

    public InventoryController(InventoryUseCase inventoryUseCase) {
        this.inventoryUseCase = inventoryUseCase;
    }

    @GetMapping("/stock")
    public List<StockItemResponse> findAllStock() {
        return inventoryUseCase.findAllStock().stream()
                .map(InventoryDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/stock/{productId}")
    public StockItemResponse getStock(@PathVariable UUID productId) {
        return InventoryDtoMapper.toResponse(inventoryUseCase.getStock(productId));
    }

    @PostMapping("/stock/{productId}/consume")
    public StockItemResponse consume(
            @PathVariable UUID productId,
            @Valid @RequestBody ConsumeStockRequest request) {
        return InventoryDtoMapper.toResponse(inventoryUseCase.consume(
                new ConsumeStockCommand(productId, request.quantity())));
    }

    @PostMapping("/stock/{productId}/write-off-expired")
    public StockItemResponse writeOffExpired(@PathVariable UUID productId) {
        return InventoryDtoMapper.toResponse(inventoryUseCase.writeOffExpired(productId));
    }

    @PostMapping("/stock/write-off-expired")
    public List<StockItemResponse> writeOffAllExpired() {
        return inventoryUseCase.writeOffAllExpired().stream()
                .map(InventoryDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/stock/{productId}/movements")
    public List<StockMovementResponse> movements(@PathVariable UUID productId) {
        return inventoryUseCase.findMovements(productId).stream()
                .map(InventoryDtoMapper::toResponse)
                .toList();
    }

    @PostMapping("/stock/{productId}/inventory-counts")
    public ResponseEntity<InventoryCountResponse> takeInventory(
            @PathVariable UUID productId,
            @Valid @RequestBody TakeInventoryRequest request) {
        InventoryCountResponse response = InventoryDtoMapper.toResponse(
                inventoryUseCase.takeInventory(
                        new TakeInventoryCommand(productId, request.countedQuantities())));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/stock/{productId}/inventory-counts")
    public List<InventoryCountResponse> inventoryCounts(@PathVariable UUID productId) {
        return inventoryUseCase.findInventoryCounts(productId).stream()
                .map(InventoryDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/inventory-counts/{id}")
    public InventoryCountResponse getInventoryCount(@PathVariable UUID id) {
        return InventoryDtoMapper.toResponse(inventoryUseCase.getInventoryCount(id));
    }

    @PostMapping("/inventory-counts/{id}/adjust")
    public InventoryCountResponse adjustInventory(@PathVariable UUID id) {
        return InventoryDtoMapper.toResponse(inventoryUseCase.adjustInventory(id));
    }

    @GetMapping("/critical-alerts")
    public List<CriticalStockAlertResponse> criticalAlerts() {
        return inventoryUseCase.findCriticalAlerts().stream()
                .map(InventoryDtoMapper::toResponse)
                .toList();
    }
}
