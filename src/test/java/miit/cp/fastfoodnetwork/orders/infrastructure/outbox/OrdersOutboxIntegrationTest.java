package miit.cp.fastfoodnetwork.orders.infrastructure.outbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;
import miit.cp.fastfoodnetwork.orders.application.command.AddOrderItemCommand;
import miit.cp.fastfoodnetwork.orders.application.port.in.CustomerOrderUseCase;
import miit.cp.fastfoodnetwork.orders.domain.CustomerOrder;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(properties = {
        "app.analytics.clickhouse-schema=false",
        "app.outbox.initial-delay-ms=3600000"
})
@Testcontainers(disabledWithoutDocker = true)
class OrdersOutboxIntegrationTest {

    private static final UUID DISH_ID =
            UUID.fromString("50000000-0000-0000-0000-000000000001");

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
    private CustomerOrderUseCase orderUseCase;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void completionPersistsOrderAndOutboxExactlyOnce() {
        CustomerOrder draft = orderUseCase.createDraft();
        UUID orderId = draft.getId();
        orderUseCase.addItem(new AddOrderItemCommand(orderId, DISH_ID, 2));
        orderUseCase.place(orderId);
        orderUseCase.startCooking(orderId);
        UUID itemId = orderUseCase.get(orderId).getItems().getFirst().getId();
        orderUseCase.markItemPrepared(orderId, itemId);
        orderUseCase.complete(orderId);

        Long completedOrders = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM orders_customer_order c "
                        + "WHERE c.id = CAST(? AS UUID) AND c.status = 'COMPLETED'",
                Long.class,
                orderId.toString());
        assertEquals(1L, completedOrders);
        assertEquals(1L, outboxCount(orderId));

        assertThrows(InvalidStateException.class, () -> orderUseCase.complete(orderId));
        assertEquals(1L, outboxCount(orderId));
    }

    private long outboxCount(UUID orderId) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM orders_outbox WHERE order_id = CAST(? AS UUID)",
                Long.class,
                orderId.toString());
        return count == null ? 0L : count;
    }
}
