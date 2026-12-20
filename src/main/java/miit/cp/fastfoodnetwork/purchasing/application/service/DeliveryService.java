package miit.cp.fastfoodnetwork.purchasing.application.service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import miit.cp.fastfoodnetwork.purchasing.application.command.AcceptProductsCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.CheckProductsCommand;
import miit.cp.fastfoodnetwork.purchasing.application.command.DispatchDeliveryCommand;
import miit.cp.fastfoodnetwork.purchasing.application.port.in.DeliveryUseCase;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.DeliveryRepository;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.StockReceptionPort;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.StockReceptionPort.Line;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.StockReceptionPort.StockReceptionRequest;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.SupplierGatewayPort;
import miit.cp.fastfoodnetwork.purchasing.application.port.out.SupplyOrderRepository;
import miit.cp.fastfoodnetwork.purchasing.domain.Delivery;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrder;
import miit.cp.fastfoodnetwork.purchasing.domain.SupplyOrderStatus;
import miit.cp.fastfoodnetwork.shared.application.RestaurantClock;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;
import miit.cp.fastfoodnetwork.shared.domain.InvalidStateException;
import miit.cp.fastfoodnetwork.shared.domain.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DeliveryService implements DeliveryUseCase {

    private final DeliveryRepository deliveryRepository;
    private final SupplyOrderRepository supplyOrderRepository;
    private final SupplierGatewayPort supplierGatewayPort;
    private final StockReceptionPort stockReceptionPort;
    private final RestaurantClock clock;

    public DeliveryService(
            DeliveryRepository deliveryRepository,
            SupplyOrderRepository supplyOrderRepository,
            SupplierGatewayPort supplierGatewayPort,
            StockReceptionPort stockReceptionPort,
            RestaurantClock clock) {
        this.deliveryRepository = deliveryRepository;
        this.supplyOrderRepository = supplyOrderRepository;
        this.supplierGatewayPort = supplierGatewayPort;
        this.stockReceptionPort = stockReceptionPort;
        this.clock = clock;
    }

    @Override
    public Delivery dispatch(DispatchDeliveryCommand command) {
        Delivery delivery = loadDelivery(command.deliveryId());
        SupplyOrder order = loadOrder(delivery.getSupplyOrderId());
        if (order.getStatus() != SupplyOrderStatus.CONFIRMED) {
            throw new InvalidStateException("Отгрузка допустима только для подтверждённой закупки");
        }
        delivery.dispatch(command.externalReference(), clock.now());
        deliveryRepository.save(delivery);
        return delivery;
    }

    @Override
    public Delivery registerArrival(UUID deliveryId) {
        Delivery delivery = loadDelivery(deliveryId);
        delivery.arrive(clock.now());
        deliveryRepository.save(delivery);
        return delivery;
    }

    @Override
    public Delivery checkProducts(CheckProductsCommand command) {
        if (command == null) {
            throw new InvalidDataException("Команда проверки обязательна");
        }
        Delivery delivery = loadDelivery(command.deliveryId());
        delivery.check(command.result(), command.comment(), clock.now());
        deliveryRepository.save(delivery);
        return delivery;
    }

    @Override
    public Delivery acceptProducts(AcceptProductsCommand command) {
        if (command == null || command.deliveryId() == null) {
            throw new InvalidDataException("Команда приёмки и идентификатор поставки обязательны");
        }
        Delivery delivery = loadDelivery(command.deliveryId());
        delivery.validateAcceptance();
        Map<UUID, LocalDate> expiryDates = command.expiryDates() == null
                ? Map.of()
                : command.expiryDates();
        UUID receptionId = UUID.nameUUIDFromBytes(
                ("stock-reception:" + delivery.getId()).getBytes(StandardCharsets.UTF_8));
        List<Line> lines = delivery.getLines().stream()
                .map(line -> {
                    LocalDate expiryDate = expiryDates.get(line.id());
                    if (expiryDate == null) {
                        throw new InvalidDataException(
                                "Для строки поставки не указан срок годности");
                    }
                    return new Line(
                            delivery.getId() + ":" + line.id(),
                            line.productId(),
                            line.productName(),
                            line.unit(),
                            line.quantity().value(),
                            expiryDate);
                })
                .toList();
        UUID confirmedReceptionId = stockReceptionPort.receive(new StockReceptionRequest(
                receptionId, delivery.getId(), delivery.getSupplierId(), lines));
        delivery.accept(confirmedReceptionId, clock.now());
        deliveryRepository.save(delivery);
        return delivery;
    }

    @Override
    public Delivery rejectProducts(UUID deliveryId, String reason) {
        Delivery delivery = loadDelivery(deliveryId);
        delivery.reject(reason, clock.now());
        deliveryRepository.save(delivery);
        return delivery;
    }

    @Override
    public Delivery requestReturn(UUID deliveryId) {
        Delivery delivery = loadDelivery(deliveryId);
        delivery.requestReturn(clock.now());
        deliveryRepository.save(delivery);
        return delivery;
    }

    @Override
    public Delivery confirmReturn(UUID deliveryId) {
        Delivery delivery = loadDelivery(deliveryId);
        delivery.validateReturnConfirmation();
        supplierGatewayPort.requestReturnPickup(delivery.getId(), delivery.getSupplierId());
        delivery.confirmReturn(clock.now());
        deliveryRepository.save(delivery);
        return delivery;
    }

    @Override
    public Delivery cancel(UUID deliveryId) {
        Delivery delivery = loadDelivery(deliveryId);
        delivery.cancel(clock.now());
        deliveryRepository.save(delivery);
        return delivery;
    }

    @Override
    @Transactional(readOnly = true)
    public Delivery get(UUID deliveryId) {
        return loadDelivery(deliveryId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Delivery> findAll() {
        return deliveryRepository.findAll();
    }

    private Delivery loadDelivery(UUID id) {
        if (id == null) {
            throw new InvalidDataException("Идентификатор поставки обязателен");
        }
        return deliveryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Поставка не найдена"));
    }

    private SupplyOrder loadOrder(UUID id) {
        return supplyOrderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Заказ поставщику не найден"));
    }
}
