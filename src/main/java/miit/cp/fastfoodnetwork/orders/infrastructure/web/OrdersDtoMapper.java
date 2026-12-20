package miit.cp.fastfoodnetwork.orders.infrastructure.web;

import miit.cp.fastfoodnetwork.orders.application.model.MenuDish;
import miit.cp.fastfoodnetwork.orders.domain.CustomerOrder;
import miit.cp.fastfoodnetwork.orders.domain.OrderItem;
import miit.cp.fastfoodnetwork.orders.infrastructure.web.dto.CustomerOrderResponse;
import miit.cp.fastfoodnetwork.orders.infrastructure.web.dto.MenuDishResponse;
import miit.cp.fastfoodnetwork.orders.infrastructure.web.dto.OrderItemResponse;

public final class OrdersDtoMapper {

    private OrdersDtoMapper() {
    }

    public static CustomerOrderResponse toResponse(CustomerOrder order) {
        return new CustomerOrderResponse(
                order.getId(),
                order.getStatus(),
                order.getTotalAmount().amount(),
                order.getCreatedAt(),
                order.getPlacedAt(),
                order.getCookingStartedAt(),
                order.getReadyAt(),
                order.getCompletedAt(),
                order.getCancelledAt(),
                order.getItems().stream().map(OrdersDtoMapper::toResponse).toList());
    }

    public static OrderItemResponse toResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getDishId(),
                item.getDishName(),
                item.getUnitPrice().amount(),
                item.getQuantity(),
                item.isPrepared(),
                item.getPreparedAt(),
                item.getCreatedAt());
    }

    public static MenuDishResponse toResponse(MenuDish dish) {
        return new MenuDishResponse(dish.id(), dish.name(), dish.price(), dish.available());
    }
}
