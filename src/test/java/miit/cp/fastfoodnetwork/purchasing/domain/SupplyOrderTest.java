package miit.cp.fastfoodnetwork.purchasing.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.domain.event.SupplyOrderConfirmed;
import miit.cp.fastfoodnetwork.purchasing.domain.event.SupplyOrderCreated;
import miit.cp.fastfoodnetwork.purchasing.domain.event.SupplyOrderRejected;
import miit.cp.fastfoodnetwork.purchasing.domain.event.SupplyOrderSent;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;
import org.junit.jupiter.api.Test;

class SupplyOrderTest {

    private static final Instant NOW = Instant.parse("2026-12-20T10:00:00Z");
    private static final UUID SUPPLIER_ID = UUID.randomUUID();
    private static final UUID PRODUCT_ID = UUID.randomUUID();

    @Test
    void draftAllowsLineChangesAndCreatesExpectedEvent() {
        SupplyOrder order = SupplyOrder.createDraft(SUPPLIER_ID, "Поставщик", NOW);

        assertInstanceOf(SupplyOrderCreated.class, order.createdEvent());
        SupplyOrderLine line = order.addLine(
                PRODUCT_ID, "Мука", "кг", Quantity.of(new BigDecimal("10")), NOW);
        order.changeLine(line.getId(), Quantity.of(new BigDecimal("12.500")));

        assertEquals(SupplyOrderStatus.DRAFT, order.getStatus());
        assertEquals(new BigDecimal("12.500"), order.getLines().getFirst().getQuantity().value());

        order.removeLine(line.getId());
        assertTrue(order.getLines().isEmpty());
    }

    @Test
    void emptyOrderCannotBeSent() {
        SupplyOrder order = SupplyOrder.createDraft(SUPPLIER_ID, "Поставщик", NOW);

        assertThrows(InvalidStateException.class, () -> order.send(NOW));
        assertEquals(SupplyOrderStatus.DRAFT, order.getStatus());
    }

    @Test
    void sentOrderIsFixedAndCanBeConfirmed() {
        SupplyOrder order = draftWithLine();

        assertInstanceOf(SupplyOrderSent.class, order.send(NOW.plusSeconds(1)));
        assertNotNull(order.getSentAt());
        assertEquals(SupplyOrderStatus.SENT, order.getStatus());

        UUID lineId = order.getLines().getFirst().getId();
        assertThrows(InvalidStateException.class,
                () -> order.changeLine(lineId, Quantity.of(new BigDecimal("9"))));
        assertThrows(InvalidStateException.class,
                () -> order.addLine(PRODUCT_ID, "Мука", "кг", Quantity.of(BigDecimal.ONE), NOW));

        var event = order.registerSupplierResponse(
                SupplierDecision.CONFIRMED, "Подтверждаем", NOW.plusSeconds(2));

        assertInstanceOf(SupplyOrderConfirmed.class, event);
        assertEquals(SupplyOrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    void supplierRejectionChangesStatus() {
        SupplyOrder order = draftWithLine();
        order.send(NOW);

        var event = order.registerSupplierResponse(
                SupplierDecision.REJECTED, "Нет товара", NOW.plusSeconds(2));

        assertInstanceOf(SupplyOrderRejected.class, event);
        assertEquals(SupplyOrderStatus.REJECTED, order.getStatus());
    }

    @Test
    void supplierResponseIsAllowedOnlyOnce() {
        SupplyOrder order = draftWithLine();
        order.send(NOW);
        order.registerSupplierResponse(SupplierDecision.CONFIRMED, null, NOW);

        assertThrows(InvalidStateException.class,
                () -> order.registerSupplierResponse(SupplierDecision.REJECTED, null, NOW));
    }

    @Test
    void quantityMustBePositiveAndHaveAtMostThreeDecimals() {
        assertThrows(InvalidDataException.class, () -> Quantity.of(BigDecimal.ZERO));
        assertThrows(InvalidDataException.class, () -> Quantity.of(new BigDecimal("-1")));
        assertThrows(InvalidDataException.class, () -> Quantity.of(new BigDecimal("1.0001")));
        assertEquals(new BigDecimal("1.234"),
                Quantity.of(new BigDecimal("1.234")).value());
    }

    private SupplyOrder draftWithLine() {
        SupplyOrder order = SupplyOrder.createDraft(SUPPLIER_ID, "Поставщик", NOW);
        order.addLine(PRODUCT_ID, "Мука", "кг", Quantity.of(new BigDecimal("10")), NOW);
        return order;
    }
}
