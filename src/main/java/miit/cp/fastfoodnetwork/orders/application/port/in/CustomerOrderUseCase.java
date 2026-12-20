package miit.cp.fastfoodnetwork.orders.application.port.in;

import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.orders.application.command.AddOrderItemCommand;
import miit.cp.fastfoodnetwork.orders.application.command.ChangeOrderItemCommand;
import miit.cp.fastfoodnetwork.orders.application.command.RemoveOrderItemCommand;
import miit.cp.fastfoodnetwork.orders.domain.CustomerOrder;

public interface CustomerOrderUseCase {

    CustomerOrder createDraft();

    CustomerOrder addItem(AddOrderItemCommand command);

    CustomerOrder changeItemQuantity(ChangeOrderItemCommand command);

    CustomerOrder removeItem(RemoveOrderItemCommand command);

    CustomerOrder place(UUID orderId);

    CustomerOrder startCooking(UUID orderId);

    CustomerOrder markItemPrepared(UUID orderId, UUID itemId);

    CustomerOrder complete(UUID orderId);

    CustomerOrder cancel(UUID orderId);

    CustomerOrder get(UUID orderId);

    List<CustomerOrder> findAll();

    List<CustomerOrder> findKitchenBoard();

    List<CustomerOrder> findHistory();
}
