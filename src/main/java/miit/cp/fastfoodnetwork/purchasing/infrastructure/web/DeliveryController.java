package miit.cp.fastfoodnetwork.purchasing.infrastructure.web;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.application.command.AcceptProductsCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.CheckProductsCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.DispatchDeliveryCommand;
import miit.cp.fastfoodnetwork.purchasing.application.port.in.DeliveryUseCase;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.AcceptProductsRequest;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.CheckProductsRequest;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.DeliveryResponse;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.DispatchDeliveryRequest;
import miit.cp.fastfoodnetwork.purchasing.infrastructure.web.dto.RejectProductsRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/purchasing/deliveries")
public class DeliveryController {

    private final DeliveryUseCase deliveryUseCase;

    public DeliveryController(DeliveryUseCase deliveryUseCase) {
        this.deliveryUseCase = deliveryUseCase;
    }

    @GetMapping
    public List<DeliveryResponse> findAll() {
        return deliveryUseCase.findAll().stream()
                .map(PurchasingDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public DeliveryResponse get(@PathVariable UUID id) {
        return PurchasingDtoMapper.toResponse(deliveryUseCase.get(id));
    }

    @PostMapping("/{id}/dispatch")
    public DeliveryResponse dispatch(
            @PathVariable UUID id,
            @Valid @RequestBody DispatchDeliveryRequest request) {
        return PurchasingDtoMapper.toResponse(deliveryUseCase.dispatch(
                new DispatchDeliveryCommand(id, request.externalReference())));
    }

    @PostMapping("/{id}/arrival")
    public DeliveryResponse arrive(@PathVariable UUID id) {
        return PurchasingDtoMapper.toResponse(deliveryUseCase.registerArrival(id));
    }

    @PostMapping("/{id}/check")
    public DeliveryResponse check(
            @PathVariable UUID id,
            @Valid @RequestBody CheckProductsRequest request) {
        return PurchasingDtoMapper.toResponse(deliveryUseCase.checkProducts(
                new CheckProductsCommand(id, request.result(), request.comment())));
    }

    @PostMapping("/{id}/accept")
    public DeliveryResponse accept(
            @PathVariable UUID id,
            @Valid @RequestBody AcceptProductsRequest request) {
        return PurchasingDtoMapper.toResponse(deliveryUseCase.acceptProducts(
                new AcceptProductsCommand(id, request.expiryDates())));
    }

    @PostMapping("/{id}/reject")
    public DeliveryResponse reject(
            @PathVariable UUID id,
            @Valid @RequestBody RejectProductsRequest request) {
        return PurchasingDtoMapper.toResponse(
                deliveryUseCase.rejectProducts(id, request.reason()));
    }

    @PostMapping("/{id}/return")
    public DeliveryResponse requestReturn(@PathVariable UUID id) {
        return PurchasingDtoMapper.toResponse(deliveryUseCase.requestReturn(id));
    }

    @PostMapping("/{id}/confirm-return")
    public DeliveryResponse confirmReturn(@PathVariable UUID id) {
        return PurchasingDtoMapper.toResponse(deliveryUseCase.confirmReturn(id));
    }

    @PostMapping("/{id}/cancel")
    public DeliveryResponse cancel(@PathVariable UUID id) {
        return PurchasingDtoMapper.toResponse(deliveryUseCase.cancel(id));
    }
}
