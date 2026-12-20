package miit.cp.fastfoodnetwork.orders.domain.event;

import java.time.Instant;
import java.util.UUID;

public interface OrderEvent {

    UUID aggregateId();

    Instant occurredAt();
}
