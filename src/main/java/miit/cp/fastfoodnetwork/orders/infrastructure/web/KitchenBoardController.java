package miit.cp.fastfoodnetwork.orders.infrastructure.web;

import java.util.List;
import miit.cp.fastfoodnetwork.orders.application.port.in.CustomerOrderUseCase;
import miit.cp.fastfoodnetwork.orders.infrastructure.web.dto.CustomerOrderResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/kitchen")
public class KitchenBoardController {

    private final CustomerOrderUseCase orderUseCase;

    public KitchenBoardController(CustomerOrderUseCase orderUseCase) {
        this.orderUseCase = orderUseCase;
    }

    @GetMapping("/board")
    public List<CustomerOrderResponse> board() {
        return orderUseCase.findKitchenBoard().stream()
                .map(OrdersDtoMapper::toResponse)
                .toList();
    }
}
