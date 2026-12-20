package miit.cp.fastfoodnetwork.purchasing.infrastructure.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.application.command.AddSupplyOrderLineCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.ChangeSupplyOrderLineCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.CreateSupplyOrderCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.RegisterSupplierResponseCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.RemoveSupplyOrderLineCommand;
import miit.cp.fastfoodnetwork.purchasing.application.port.in.SupplyOrderUseCase;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrder;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrderStatus;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;
import miit.cp.fastfoodnetwork.shared.infrastructure.web.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class SupplyOrderControllerTest {

    private static final UUID ORDER_ID = UUID.fromString("30000000-0000-0000-0000-000000000001");
    private static final UUID SUPPLIER_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");

    @Test
    void createReturnsCreatedSupplyOrder() throws Exception {
        MockMvc mockMvc = mockMvc(new StubSupplyOrderUseCase());

        mockMvc.perform(post("/api/purchasing/supply-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"supplierId\":\"" + SUPPLIER_ID + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ORDER_ID.toString()))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.lines").isArray());
    }

    @Test
    void invalidStateIsMappedToConflict() throws Exception {
        StubSupplyOrderUseCase useCase = new StubSupplyOrderUseCase();
        useCase.sendFailure = new InvalidStateException("Нельзя отправить пустой заказ");
        MockMvc mockMvc = mockMvc(useCase);

        mockMvc.perform(post("/api/purchasing/supply-orders/{id}/send", ORDER_ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("INVALID_STATE"))
                .andExpect(jsonPath("$.message").value("Нельзя отправить пустой заказ"));
    }

    @Test
    void listReturnsOrders() throws Exception {
        MockMvc mockMvc = mockMvc(new StubSupplyOrderUseCase());

        mockMvc.perform(get("/api/purchasing/supply-orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(ORDER_ID.toString()));
    }

    private MockMvc mockMvc(SupplyOrderUseCase useCase) {
        return MockMvcBuilders.standaloneSetup(new SupplyOrderController(useCase))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private static final class StubSupplyOrderUseCase implements SupplyOrderUseCase {

        private RuntimeException sendFailure;

        @Override
        public SupplyOrder createDraft(CreateSupplyOrderCommand command) {
            return order();
        }

        @Override
        public SupplyOrder addLine(AddSupplyOrderLineCommand command) {
            return order();
        }

        @Override
        public SupplyOrder changeLine(ChangeSupplyOrderLineCommand command) {
            return order();
        }

        @Override
        public SupplyOrder removeLine(RemoveSupplyOrderLineCommand command) {
            return order();
        }

        @Override
        public SupplyOrder send(UUID supplyOrderId) {
            if (sendFailure != null) {
                throw sendFailure;
            }
            return order();
        }

        @Override
        public SupplyOrder registerSupplierResponse(RegisterSupplierResponseCommand command) {
            return order();
        }

        @Override
        public SupplyOrder get(UUID supplyOrderId) {
            return order();
        }

        @Override
        public List<SupplyOrder> findAll() {
            return List.of(order());
        }

        private SupplyOrder order() {
            return new SupplyOrder(
                    ORDER_ID,
                    SUPPLIER_ID,
                    "Поставщик",
                    SupplyOrderStatus.DRAFT,
                    null,
                    Instant.parse("2026-12-20T10:00:00Z"),
                    null,
                    null);
        }
    }
}
