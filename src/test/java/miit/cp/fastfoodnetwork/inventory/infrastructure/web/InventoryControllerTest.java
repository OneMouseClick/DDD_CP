package miit.cp.fastfoodnetwork.inventory.infrastructure.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.inventory.application.command.ConsumeStockCommand;
import miit.cp.fastfoodnetwork.inventory.application.command.ReceiveStockCommand;
import miit.cp.fastfoodnetwork.inventory.application.command.TakeInventoryCommand;
import miit.cp.fastfoodnetwork.inventory.application.model.StockItemView;
import miit.cp.fastfoodnetwork.inventory.application.port.in.InventoryUseCase;
import miit.cp.fastfoodnetwork.inventory.domain.BatchStatus;
import miit.cp.fastfoodnetwork.inventory.domain.CriticalStockAlert;
import miit.cp.fastfoodnetwork.inventory.domain.InventoryCount;
import miit.cp.fastfoodnetwork.inventory.domain.InventoryCountLine;
import miit.cp.fastfoodnetwork.inventory.domain.InventoryCountStatus;
import miit.cp.fastfoodnetwork.inventory.domain.Quantity;
import miit.cp.fastfoodnetwork.inventory.domain.StockBatch;
import miit.cp.fastfoodnetwork.inventory.domain.StockMovement;
import miit.cp.fastfoodnetwork.shared.infrastructure.web.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class InventoryControllerTest {

    private static final UUID PRODUCT_ID =
            UUID.fromString("20000000-0000-0000-0000-000000000001");
    private static final UUID BATCH_ID =
            UUID.fromString("40000000-0000-0000-0000-000000000001");

    @Test
    void stockListReturnsAvailableQuantityAndBatches() throws Exception {
        MockMvc mockMvc = mockMvc(new StubInventoryUseCase());

        mockMvc.perform(get("/api/inventory/stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productId").value(PRODUCT_ID.toString()))
                .andExpect(jsonPath("$[0].availableQuantity").value(7.5))
                .andExpect(jsonPath("$[0].batches[0].id").value(BATCH_ID.toString()));
    }

    @Test
    void consumeReturnsUpdatedStock() throws Exception {
        MockMvc mockMvc = mockMvc(new StubInventoryUseCase());

        mockMvc.perform(post("/api/inventory/stock/{productId}/consume", PRODUCT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 2.5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(2));
    }

    @Test
    void takeInventoryReturnsCreatedCount() throws Exception {
        MockMvc mockMvc = mockMvc(new StubInventoryUseCase());

        mockMvc.perform(post("/api/inventory/stock/{productId}/inventory-counts", PRODUCT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"countedQuantities\":{\"" + BATCH_ID + "\":7}}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("TAKEN"))
                .andExpect(jsonPath("$.lines[0].batchId").value(BATCH_ID.toString()));
    }

    @Test
    void invalidQuantityIsRejectedByValidation() throws Exception {
        MockMvc mockMvc = mockMvc(new StubInventoryUseCase());

        mockMvc.perform(post("/api/inventory/stock/{productId}/consume", PRODUCT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\": 0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }

    private MockMvc mockMvc(InventoryUseCase useCase) {
        return MockMvcBuilders.standaloneSetup(new InventoryController(useCase))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private static final class StubInventoryUseCase implements InventoryUseCase {

        @Override
        public UUID receive(ReceiveStockCommand command) {
            return command.receptionId();
        }

        @Override
        public StockItemView consume(ConsumeStockCommand command) {
            return stockItem();
        }

        @Override
        public StockItemView writeOffExpired(UUID productId) {
            return stockItem();
        }

        @Override
        public List<StockItemView> writeOffAllExpired() {
            return List.of(stockItem());
        }

        @Override
        public InventoryCount takeInventory(TakeInventoryCommand command) {
            return count(InventoryCountStatus.TAKEN);
        }

        @Override
        public InventoryCount adjustInventory(UUID inventoryCountId) {
            return count(InventoryCountStatus.ADJUSTED);
        }

        @Override
        public StockItemView getStock(UUID productId) {
            return stockItem();
        }

        @Override
        public List<StockItemView> findAllStock() {
            return List.of(stockItem());
        }

        @Override
        public List<StockMovement> findMovements(UUID productId) {
            return List.of(new StockMovement(
                    UUID.randomUUID(),
                    productId,
                    BATCH_ID,
                    miit.cp.fastfoodnetwork.inventory.domain.MovementType.RECEIPT,
                    Quantity.of(new BigDecimal("7.5")),
                    "delivery:1",
                    Instant.parse("2026-12-20T10:00:00Z")));
        }

        @Override
        public List<InventoryCount> findInventoryCounts(UUID productId) {
            return List.of(count(InventoryCountStatus.TAKEN));
        }

        @Override
        public InventoryCount getInventoryCount(UUID inventoryCountId) {
            return count(InventoryCountStatus.TAKEN);
        }

        @Override
        public List<CriticalStockAlert> findCriticalAlerts() {
            return List.of();
        }

        private StockItemView stockItem() {
            StockBatch batch = new StockBatch(
                    BATCH_ID,
                    PRODUCT_ID,
                    UUID.randomUUID(),
                    "source",
                    LocalDate.of(2026, 12, 31),
                    Quantity.of(new BigDecimal("7.5")),
                    Instant.parse("2026-12-20T10:00:00Z"),
                    BatchStatus.AVAILABLE);
            return new StockItemView(
                    PRODUCT_ID,
                    "Мука пшеничная",
                    "кг",
                    new BigDecimal("10"),
                    new BigDecimal("7.5"),
                    2,
                    List.of(batch));
        }

        private InventoryCount count(InventoryCountStatus status) {
            return new InventoryCount(
                    UUID.randomUUID(),
                    PRODUCT_ID,
                    1,
                    List.of(new InventoryCountLine(BATCH_ID, Quantity.of(new BigDecimal("7")))),
                    Instant.parse("2026-12-20T10:00:00Z"),
                    status,
                    status == InventoryCountStatus.ADJUSTED
                            ? Instant.parse("2026-12-20T10:05:00Z")
                            : null);
        }
    }
}
