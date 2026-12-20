package miit.cp.fastfoodnetwork.orders.infrastructure.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.orders.application.command.AddOrderItemCommand;
import miit.cp.fastfoodnetwork.orders.application.command.ChangeOrderItemCommand;
import miit.cp.fastfoodnetwork.orders.application.command.RemoveOrderItemCommand;
import miit.cp.fastfoodnetwork.orders.application.port.in.CustomerOrderUseCase;
import miit.cp.fastfoodnetwork.orders.domain.CustomerOrder;
import miit.cp.fastfoodnetwork.orders.domain.Money;
import miit.cp.fastfoodnetwork.orders.domain.OrderStatus;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;
import miit.cp.fastfoodnetwork.shared.infrastructure.web.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class CustomerOrderControllerTest {

    private static final UUID ORDER_ID =
            UUID.fromString("60000000-0000-0000-0000-000000000001");
    private static final UUID DISH_ID =
            UUID.fromString("50000000-0000-0000-0000-000000000001");
    private static final Instant NOW = Instant.parse("2026-12-20T10:00:00Z");

    @Test
    void createReturnsDraftOrder() throws Exception {
        MockMvc mockMvc = mockMvc(new StubCustomerOrderUseCase());

        mockMvc.perform(post("/api/orders"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ORDER_ID.toString()))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.items").isArray());
    }

    @Test
    void invalidTransitionIsMappedToConflict() throws Exception {
        StubCustomerOrderUseCase useCase = new StubCustomerOrderUseCase();
        useCase.completeFailure = new InvalidStateException("Выдать можно только готовый заказ");
        MockMvc mockMvc = mockMvc(useCase);

        mockMvc.perform(post("/api/orders/{id}/complete", ORDER_ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("INVALID_STATE"));
    }

    @Test
    void invalidQuantityIsRejectedByValidation() throws Exception {
        MockMvc mockMvc = mockMvc(new StubCustomerOrderUseCase());

        mockMvc.perform(post("/api/orders/{id}/items", ORDER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dishId\":\"" + DISH_ID + "\",\"quantity\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }

    private MockMvc mockMvc(CustomerOrderUseCase useCase) {
        return MockMvcBuilders.standaloneSetup(new CustomerOrderController(useCase))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private static final class StubCustomerOrderUseCase implements CustomerOrderUseCase {

        private RuntimeException completeFailure;

        @Override
        public CustomerOrder createDraft() {
            return order();
        }

        @Override
        public CustomerOrder addItem(AddOrderItemCommand command) {
            return order();
        }

        @Override
        public CustomerOrder changeItemQuantity(ChangeOrderItemCommand command) {
            return order();
        }

        @Override
        public CustomerOrder removeItem(RemoveOrderItemCommand command) {
            return order();
        }

        @Override
        public CustomerOrder place(UUID orderId) {
            return order();
        }

        @Override
        public CustomerOrder startCooking(UUID orderId) {
            return order();
        }

        @Override
        public CustomerOrder markItemPrepared(UUID orderId, UUID itemId) {
            return order();
        }

        @Override
        public CustomerOrder complete(UUID orderId) {
            if (completeFailure != null) {
                throw completeFailure;
            }
            return order();
        }

        @Override
        public CustomerOrder cancel(UUID orderId) {
            return order();
        }

        @Override
        public CustomerOrder get(UUID orderId) {
            return order();
        }

        @Override
        public List<CustomerOrder> findAll() {
            return List.of(order());
        }

        @Override
        public List<CustomerOrder> findKitchenBoard() {
            return List.of(order());
        }

        @Override
        public List<CustomerOrder> findHistory() {
            return List.of(order());
        }

        private CustomerOrder order() {
            return new CustomerOrder(
                    ORDER_ID,
                    List.of(),
                    OrderStatus.DRAFT,
                    Money.of(new BigDecimal("0.00")),
                    NOW,
                    null,
                    null,
                    null,
                    null,
                    null);
        }
    }
}
