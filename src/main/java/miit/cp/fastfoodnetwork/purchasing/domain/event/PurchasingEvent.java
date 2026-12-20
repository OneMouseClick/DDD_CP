package miit.cp.fastfoodnetwork.purchasing.domain.event;

import java.time.Instant;
import java.util.UUID;

public sealed interface PurchasingEvent
        permits SupplyOrderCreated, SupplyOrderSent, SupplyOrderConfirmed, SupplyOrderRejected,
        DeliveryExpected, DeliveryDispatched, DeliveryArrived, ProductsChecked,
        ProductsAccepted, ProductsRejected, ReturnRequested, ProductsReturned, DeliveryCancelled {

    UUID aggregateId();

    Instant occurredAt();
}
