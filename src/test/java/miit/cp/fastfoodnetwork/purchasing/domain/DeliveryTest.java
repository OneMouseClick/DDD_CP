package miit.cp.fastfoodnetwork.purchasing.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;
import org.junit.jupiter.api.Test;

class DeliveryTest {

    private static final Instant NOW = Instant.parse("2026-12-20T10:00:00Z");
    private static final UUID SUPPLIER_ID = UUID.randomUUID();
    private static final UUID PRODUCT_ID = UUID.randomUUID();

    @Test
    void acceptedDeliveryFollowsFullHappyPath() {
        Delivery delivery = expectedDelivery();

        delivery.dispatch("DISPATCH-1", NOW.plusSeconds(1));
        delivery.arrive(NOW.plusSeconds(2));
        delivery.check(InspectionResult.PASSED, "Претензий нет", NOW.plusSeconds(3));
        delivery.accept(UUID.randomUUID(), NOW.plusSeconds(4));

        assertEquals(DeliveryStatus.ACCEPTED, delivery.getStatus());
        assertEquals(InspectionResult.PASSED, delivery.getInspectionResult());
        assertNotNull(delivery.getAcceptedAt());
        assertEquals(1, delivery.getLines().size());
    }

    @Test
    void rejectedDeliveryCanBeReturned() {
        Delivery delivery = checkedDelivery(InspectionResult.FAILED);

        delivery.reject("Истёк срок годности", NOW.plusSeconds(4));
        delivery.requestReturn(NOW.plusSeconds(5));
        delivery.confirmReturn(NOW.plusSeconds(6));

        assertEquals(DeliveryStatus.RETURNED, delivery.getStatus());
        assertNotNull(delivery.getReturnedAt());
    }

    @Test
    void failedInspectionCannotBeAccepted() {
        Delivery delivery = checkedDelivery(InspectionResult.FAILED);

        assertThrows(InvalidStateException.class,
                () -> delivery.accept(UUID.randomUUID(), NOW));
        assertEquals(DeliveryStatus.CHECKED, delivery.getStatus());
    }

    @Test
    void passedInspectionCannotBeRejected() {
        Delivery delivery = checkedDelivery(InspectionResult.PASSED);

        assertThrows(InvalidStateException.class,
                () -> delivery.reject("Ошибка", NOW));
        assertEquals(DeliveryStatus.CHECKED, delivery.getStatus());
    }

    @Test
    void transitionsRequirePreviousState() {
        Delivery delivery = expectedDelivery();

        assertThrows(InvalidStateException.class, () -> delivery.arrive(NOW));
        assertThrows(InvalidStateException.class, () -> delivery.check(
                InspectionResult.PASSED, null, NOW));

        delivery.cancel(NOW);
        assertEquals(DeliveryStatus.CANCELLED, delivery.getStatus());
        assertThrows(InvalidStateException.class,
                () -> delivery.dispatch("DISPATCH-1", NOW));
    }

    private Delivery checkedDelivery(InspectionResult result) {
        Delivery delivery = expectedDelivery();
        delivery.dispatch("DISPATCH-1", NOW.plusSeconds(1));
        delivery.arrive(NOW.plusSeconds(2));
        delivery.check(result, "Заключение", NOW.plusSeconds(3));
        return delivery;
    }

    private Delivery expectedDelivery() {
        SupplyOrder order = SupplyOrder.createDraft(SUPPLIER_ID, "Поставщик", NOW);
        order.addLine(PRODUCT_ID, "Мука", "кг", Quantity.of(new BigDecimal("10")), NOW);
        order.send(NOW);
        return Delivery.schedule(order, NOW);
    }
}
