package miit.cp.fastfoodnetwork.orders.infrastructure.web;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.orders.application.command.AddOrderItemCommand;
import miit.cp.fastfoodnetwork.orders.application.command.ChangeOrderItemCommand;
import miit.cp.fastfoodnetwork.orders.application.command.RemoveOrderItemCommand;
import miit.cp.fastfoodnetwork.orders.application.port.in.CustomerOrderUseCase;
import miit.cp.fastfoodnetwork.orders.infrastructure.web.dto.AddOrderItemRequest;
import miit.cp.fastfoodnetwork.orders.infrastructure.web.dto.ChangeOrderItemRequest;
import miit.cp.fastfoodnetwork.orders.infrastructure.web.dto.CustomerOrderResponse;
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
@RequestMapping("/api/orders")
public class CustomerOrderController {

    private final CustomerOrderUseCase orderUseCase;

    public CustomerOrderController(CustomerOrderUseCase orderUseCase) {
        this.orderUseCase = orderUseCase;
    }

    @PostMapping
    public ResponseEntity<CustomerOrderResponse> createDraft() {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(OrdersDtoMapper.toResponse(orderUseCase.createDraft()));
    }

    @GetMapping
    public List<CustomerOrderResponse> findAll() {
        return orderUseCase.findAll().stream()
                .map(OrdersDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public CustomerOrderResponse get(@PathVariable UUID id) {
        return OrdersDtoMapper.toResponse(orderUseCase.get(id));
    }

    @GetMapping("/history")
    public List<CustomerOrderResponse> history() {
        return orderUseCase.findHistory().stream()
                .map(OrdersDtoMapper::toResponse)
                .toList();
    }

    @PostMapping("/{id}/items")
    public CustomerOrderResponse addItem(
            @PathVariable UUID id,
            @Valid @RequestBody AddOrderItemRequest request) {
        return OrdersDtoMapper.toResponse(orderUseCase.addItem(
                new AddOrderItemCommand(id, request.dishId(), request.quantity())));
    }

    @PutMapping("/{id}/items/{itemId}")
    public CustomerOrderResponse changeItem(
            @PathVariable UUID id,
            @PathVariable UUID itemId,
            @Valid @RequestBody ChangeOrderItemRequest request) {
        return OrdersDtoMapper.toResponse(orderUseCase.changeItemQuantity(
                new ChangeOrderItemCommand(id, itemId, request.quantity())));
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public ResponseEntity<Void> removeItem(@PathVariable UUID id, @PathVariable UUID itemId) {
        orderUseCase.removeItem(new RemoveOrderItemCommand(id, itemId));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/place")
    public CustomerOrderResponse place(@PathVariable UUID id) {
        return OrdersDtoMapper.toResponse(orderUseCase.place(id));
    }

    @PostMapping("/{id}/start-cooking")
    public CustomerOrderResponse startCooking(@PathVariable UUID id) {
        return OrdersDtoMapper.toResponse(orderUseCase.startCooking(id));
    }

    @PostMapping("/{id}/items/{itemId}/prepared")
    public CustomerOrderResponse markPrepared(
            @PathVariable UUID id, @PathVariable UUID itemId) {
        return OrdersDtoMapper.toResponse(orderUseCase.markItemPrepared(id, itemId));
    }

    @PostMapping("/{id}/complete")
    public CustomerOrderResponse complete(@PathVariable UUID id) {
        return OrdersDtoMapper.toResponse(orderUseCase.complete(id));
    }

    @PostMapping("/{id}/cancel")
    public CustomerOrderResponse cancel(@PathVariable UUID id) {
        return OrdersDtoMapper.toResponse(orderUseCase.cancel(id));
    }
}
