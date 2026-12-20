package miit.cp.fastfoodnetwork.purchasing.application.port.in;

import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.application.command.AcceptProductsCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.CheckProductsCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.DispatchDeliveryCommand;
import miit.cp.fastfoodnetwork.purchasing.domain.Delivery;

public interface DeliveryUseCase {

    Delivery dispatch(DispatchDeliveryCommand command);

    Delivery registerArrival(UUID deliveryId);

    Delivery checkProducts(CheckProductsCommand command);

    Delivery acceptProducts(AcceptProductsCommand command);

    Delivery rejectProducts(UUID deliveryId, String reason);

    Delivery requestReturn(UUID deliveryId);

    Delivery confirmReturn(UUID deliveryId);

    Delivery cancel(UUID deliveryId);

    Delivery get(UUID deliveryId);

    List<Delivery> findAll();
}
