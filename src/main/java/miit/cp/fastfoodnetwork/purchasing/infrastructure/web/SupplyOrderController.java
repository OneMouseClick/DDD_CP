package miit.cp.fastfoodnetwork.purchasing.infrastructure.web;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.application.command.AddSupplyOrderLineCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.ChangeSupplyOrderLineCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.CreateSupplyOrderCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.RegisterSupplierResponseCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.RemoveSupplyOrderLineCommand;
import miit.cp.fastfoodnetwork.purchasing.application.port.in.SupplyOrderUseCase;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.AddSupplyOrderLineRequest;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.ChangeSupplyOrderLineRequest;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.CreateSupplyOrderRequest;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.RegisterSupplierResponseRequest;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.SupplyOrderResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/purchasing/supply-orders")
public class SupplyOrderController {

    private final SupplyOrderUseCase supplyOrderUseCase;

    public SupplyOrderController(SupplyOrderUseCase supplyOrderUseCase) {
        this.supplyOrderUseCase = supplyOrderUseCase;
    }

    @PostMapping
    public ResponseEntity<SupplyOrderResponse> create(
            @Valid @RequestBody CreateSupplyOrderRequest request) {
        var order = supplyOrderUseCase.createDraft(
                new CreateSupplyOrderCommand(request.supplierId()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PurchasingDtoMapper.toResponse(order));
    }

    @GetMapping
    public List<SupplyOrderResponse> findAll() {
        return supplyOrderUseCase.findAll().stream()
                .map(PurchasingDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public SupplyOrderResponse get(@PathVariable UUID id) {
        return PurchasingDtoMapper.toResponse(supplyOrderUseCase.get(id));
    }

    @PostMapping("/{id}/lines")
    public SupplyOrderResponse addLine(
            @PathVariable UUID id,
            @Valid @RequestBody AddSupplyOrderLineRequest request) {
        return PurchasingDtoMapper.toResponse(supplyOrderUseCase.addLine(
                new AddSupplyOrderLineCommand(id, request.productId(), request.quantity())));
    }

    @PutMapping("/{id}/lines/{lineId}")
    public SupplyOrderResponse changeLine(
            @PathVariable UUID id,
            @PathVariable UUID lineId,
            @Valid @RequestBody ChangeSupplyOrderLineRequest request) {
        return PurchasingDtoMapper.toResponse(supplyOrderUseCase.changeLine(
                new ChangeSupplyOrderLineCommand(id, lineId, request.quantity())));
    }

    @DeleteMapping("/{id}/lines/{lineId}")
    public ResponseEntity<Void> removeLine(@PathVariable UUID id, @PathVariable UUID lineId) {
        supplyOrderUseCase.removeLine(new RemoveSupplyOrderLineCommand(id, lineId));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/send")
    public SupplyOrderResponse send(@PathVariable UUID id) {
        return PurchasingDtoMapper.toResponse(supplyOrderUseCase.send(id));
    }

    @PostMapping("/{id}/supplier-response")
    public SupplyOrderResponse registerSupplierResponse(
            @PathVariable UUID id,
            @Valid @RequestBody RegisterSupplierResponseRequest request) {
        return PurchasingDtoMapper.toResponse(supplyOrderUseCase.registerSupplierResponse(
                new RegisterSupplierResponseCommand(id, request.decision(), request.comment())));
    }
}
