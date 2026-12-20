package miit.cp.fastfoodnetwork.purchasing.infrastructure.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.application.command.AddSupplyOrderLineCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.AcceptProductsCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.CheckProductsCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.CreateSupplyOrderCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.DispatchDeliveryCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.RegisterSupplierResponseCommand;
import miit.cp.fastfoodnetwork.purchasing.application.port.in.DeliveryUseCase;
import miit.cp.fastfoodnetwork.purchasing.application.port.in.SupplyOrderUseCase;
import miit.cp.fastfoodnetwork.purchasing.domain.Delivery;
import miit.cp.fastfoodnetwork.purchasing.domain.DeliveryStatus;
import miit.cp.fastfoodnetwork.purchasing.domain.InspectionResult;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplierDecision;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrder;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class PurchasingPersistenceIntegrationTest {

    private static final UUID SUPPLIER_ID =
            UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final UUID PRODUCT_ID =
            UUID.fromString("20000000-0000-0000-0000-000000000001");

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private SupplyOrderUseCase supplyOrderUseCase;

    @Autowired
    private DeliveryUseCase deliveryUseCase;

    @Test
    void purchasingScenarioIsPersistedAndRepeatedAcceptanceIsRejected() {
        SupplyOrder order = supplyOrderUseCase.createDraft(
                new CreateSupplyOrderCommand(SUPPLIER_ID));
        supplyOrderUseCase.addLine(new AddSupplyOrderLineCommand(
                order.getId(), PRODUCT_ID, new BigDecimal("12.500")));
        supplyOrderUseCase.send(order.getId());
        supplyOrderUseCase.registerSupplierResponse(new RegisterSupplierResponseCommand(
                order.getId(), SupplierDecision.CONFIRMED, "Подтверждено"));

        Delivery delivery = deliveryUseCase.findAll().stream()
                .filter(item -> item.getSupplyOrderId().equals(order.getId()))
                .findFirst()
                .orElseThrow();
        deliveryUseCase.dispatch(new DispatchDeliveryCommand(delivery.getId(), "DISPATCH-42"));
        deliveryUseCase.registerArrival(delivery.getId());
        deliveryUseCase.checkProducts(
                new CheckProductsCommand(delivery.getId(), InspectionResult.PASSED, "Годно"));
        Delivery accepted = deliveryUseCase.acceptProducts(new AcceptProductsCommand(
                delivery.getId(),
                java.util.Map.of(
                        delivery.getLines().getFirst().id(), LocalDate.of(2026, 12, 31))));

        assertEquals(DeliveryStatus.ACCEPTED, accepted.getStatus());
        assertNotNull(accepted.getStockReceptionId());
        assertEquals(new BigDecimal("12.500"),
                accepted.getLines().getFirst().quantity().value());
        assertThrows(InvalidStateException.class,
                () -> deliveryUseCase.acceptProducts(new AcceptProductsCommand(
                        delivery.getId(),
                        java.util.Map.of(
                                delivery.getLines().getFirst().id(), LocalDate.of(2026, 12, 31)))));
        assertEquals(
                accepted.getStockReceptionId(),
                deliveryUseCase.get(delivery.getId()).getStockReceptionId());
    }
}
