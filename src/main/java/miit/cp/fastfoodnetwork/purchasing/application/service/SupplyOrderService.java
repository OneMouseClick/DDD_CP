package miit.cp.fastfoodnetwork.purchasing.application.service;

import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.application.command.AddSupplyOrderLineCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.ChangeSupplyOrderLineCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.CreateSupplyOrderCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.RegisterSupplierResponseCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.RemoveSupplyOrderLineCommand;
import miit.cp.fastfoodnetwork.purchasing.application.model.ProductInfo;
import miit.cp.fastfoodnetwork.purchasing.application.model.SupplierInfo;
import miit.cp.fastfoodnetwork.purchasing.application.port.in.SupplyOrderUseCase;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.DeliveryRepository;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.ReferenceDataPort;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.SupplierGatewayPort;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.SupplyOrderRepository;
import miit.cp.fastfoodnetwork.purchasing.domain.Delivery;
import miit.cp.fastfoodnetwork.purchasing.domain.Quantity;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplierDecision;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrder;
import miit.cp.fastfoodnetwork.shared.application.RestaurantClock;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;
import miit.cp.fastfoodnetwork.shared.domain.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SupplyOrderService implements SupplyOrderUseCase {

    private final SupplyOrderRepository supplyOrderRepository;
    private final DeliveryRepository deliveryRepository;
    private final ReferenceDataPort referenceDataPort;
    private final SupplierGatewayPort supplierGatewayPort;
    private final RestaurantClock clock;

    public SupplyOrderService(
            SupplyOrderRepository supplyOrderRepository,
            DeliveryRepository deliveryRepository,
            ReferenceDataPort referenceDataPort,
            SupplierGatewayPort supplierGatewayPort,
            RestaurantClock clock) {
        this.supplyOrderRepository = supplyOrderRepository;
        this.deliveryRepository = deliveryRepository;
        this.referenceDataPort = referenceDataPort;
        this.supplierGatewayPort = supplierGatewayPort;
        this.clock = clock;
    }

    @Override
    public SupplyOrder createDraft(CreateSupplyOrderCommand command) {
        if (command == null || command.supplierId() == null) {
            throw new InvalidDataException("Идентификатор поставщика обязателен");
        }
        SupplierInfo supplier = referenceDataPort.findSupplier(command.supplierId())
                .orElseThrow(() -> new NotFoundException("Поставщик не найден"));
        SupplyOrder order = SupplyOrder.createDraft(supplier.id(), supplier.name(), clock.now());
        supplyOrderRepository.save(order);
        return order;
    }

    @Override
    public SupplyOrder addLine(AddSupplyOrderLineCommand command) {
        SupplyOrder order = loadOrder(command.supplyOrderId());
        ProductInfo product = referenceDataPort.findProduct(command.productId())
                .orElseThrow(() -> new NotFoundException("Продукт не найден"));
        order.addLine(
                product.id(), product.name(), product.unit(), Quantity.of(command.quantity()), clock.now());
        supplyOrderRepository.save(order);
        return order;
    }

    @Override
    public SupplyOrder changeLine(ChangeSupplyOrderLineCommand command) {
        SupplyOrder order = loadOrder(command.supplyOrderId());
        order.changeLine(command.lineId(), Quantity.of(command.quantity()));
        supplyOrderRepository.save(order);
        return order;
    }

    @Override
    public SupplyOrder removeLine(RemoveSupplyOrderLineCommand command) {
        SupplyOrder order = loadOrder(command.supplyOrderId());
        order.removeLine(command.lineId());
        supplyOrderRepository.save(order);
        return order;
    }

    @Override
    public SupplyOrder send(UUID supplyOrderId) {
        SupplyOrder order = loadOrder(supplyOrderId);
        order.validateForSending();
        supplierGatewayPort.sendSupplyOrder(order.getId(), order.getSupplierId());
        order.send(clock.now());
        deliveryRepository.save(Delivery.schedule(order, clock.now()));
        supplyOrderRepository.save(order);
        return order;
    }

    @Override
    public SupplyOrder registerSupplierResponse(RegisterSupplierResponseCommand command) {
        SupplyOrder order = loadOrder(command.supplyOrderId());
        order.registerSupplierResponse(command.decision(), command.comment(), clock.now());
        if (command.decision() == SupplierDecision.REJECTED) {
            Delivery delivery = deliveryRepository.findBySupplyOrderId(order.getId())
                    .orElseThrow(() -> new NotFoundException("Ожидаемая поставка не найдена"));
            delivery.cancel(clock.now());
            deliveryRepository.save(delivery);
        }
        supplyOrderRepository.save(order);
        return order;
    }

    @Override
    @Transactional(readOnly = true)
    public SupplyOrder get(UUID supplyOrderId) {
        return loadOrder(supplyOrderId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplyOrder> findAll() {
        return supplyOrderRepository.findAll();
    }

    private SupplyOrder loadOrder(UUID id) {
        if (id == null) {
            throw new InvalidDataException("Идентификатор заказа поставщику обязателен");
        }
        return supplyOrderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Заказ поставщику не найден"));
    }
}
