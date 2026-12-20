package miit.cp.fastfoodnetwork.orders.application.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import miit.cp.fastfoodnetwork.orders.application.command.AddOrderItemCommand;
import miit.cp.fastfoodnetwork.orders.application.command.ChangeOrderItemCommand;
import miit.cp.fastfoodnetwork.orders.application.command.RemoveOrderItemCommand;
import miit.cp.fastfoodnetwork.orders.application.model.MenuDish;
import miit.cp.fastfoodnetwork.orders.application.port.in.CustomerOrderUseCase;
import miit.cp.fastfoodnetwork.orders.application.port.out.CustomerOrderRepository;
import miit.cp.fastfoodnetwork.orders.application.port.out.MenuCatalogPort;
import miit.cp.fastfoodnetwork.orders.application.port.out.OrderOutboxPort;
import miit.cp.fastfoodnetwork.orders.domain.CustomerOrder;
import miit.cp.fastfoodnetwork.orders.domain.Money;
import miit.cp.fastfoodnetwork.orders.domain.OrderStatus;
import miit.cp.fastfoodnetwork.orders.domain.event.CustomerOrderCompleted;
import miit.cp.fastfoodnetwork.shared.application.RestaurantClock;
import miit.cp.fastfoodnetwork.shared.domain.InvalidDataException;
import miit.cp.fastfoodnetwork.shared.domain.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerOrderService implements CustomerOrderUseCase {

    private final CustomerOrderRepository orderRepository;
    private final MenuCatalogPort menuCatalogPort;
    private final OrderOutboxPort outboxPort;
    private final RestaurantClock clock;

    public CustomerOrderService(
            CustomerOrderRepository orderRepository,
            MenuCatalogPort menuCatalogPort,
            OrderOutboxPort outboxPort,
            RestaurantClock clock) {
        this.orderRepository = orderRepository;
        this.menuCatalogPort = menuCatalogPort;
        this.outboxPort = outboxPort;
        this.clock = clock;
    }

    @Override
    public CustomerOrder createDraft() {
        CustomerOrder order = CustomerOrder.createDraft(clock.now());
        orderRepository.save(order);
        return order;
    }

    @Override
    public CustomerOrder addItem(AddOrderItemCommand command) {
        if (command == null || command.orderId() == null) {
            throw new InvalidDataException("Идентификатор заказа обязателен");
        }
        CustomerOrder order = loadOrder(command.orderId());
        MenuDish dish = menuCatalogPort.findDish(command.dishId())
                .orElseThrow(() -> new NotFoundException("Блюдо не найдено"));
        if (!dish.available()) {
            throw new InvalidDataException("Блюдо недоступно для заказа");
        }
        order.addItem(
                dish.id(),
                dish.name(),
                Money.of(dish.price()),
                command.quantity(),
                clock.now());
        orderRepository.save(order);
        return order;
    }

    @Override
    public CustomerOrder changeItemQuantity(ChangeOrderItemCommand command) {
        CustomerOrder order = loadOrder(command.orderId());
        order.changeItemQuantity(command.itemId(), command.quantity(), clock.now());
        orderRepository.save(order);
        return order;
    }

    @Override
    public CustomerOrder removeItem(RemoveOrderItemCommand command) {
        CustomerOrder order = loadOrder(command.orderId());
        order.removeItem(command.itemId(), clock.now());
        orderRepository.save(order);
        return order;
    }

    @Override
    public CustomerOrder place(UUID orderId) {
        CustomerOrder order = loadOrder(orderId);
        order.place(clock.now());
        orderRepository.save(order);
        return order;
    }

    @Override
    public CustomerOrder startCooking(UUID orderId) {
        CustomerOrder order = loadOrder(orderId);
        order.startCooking(clock.now());
        orderRepository.save(order);
        return order;
    }

    @Override
    public CustomerOrder markItemPrepared(UUID orderId, UUID itemId) {
        CustomerOrder order = loadOrder(orderId);
        order.markItemPrepared(itemId, clock.now());
        orderRepository.save(order);
        return order;
    }

    @Override
    public CustomerOrder complete(UUID orderId) {
        CustomerOrder order = loadOrder(orderId);
        Instant now = clock.now();
        CustomerOrderCompleted event = order.complete(now);
        orderRepository.save(order);
        UUID eventId = UUID.randomUUID();
        outboxPort.appendCustomerOrderCompleted(
                eventId, event.orderId(), event.totalAmount(), event.completedAt());
        return order;
    }

    @Override
    public CustomerOrder cancel(UUID orderId) {
        CustomerOrder order = loadOrder(orderId);
        order.cancel(clock.now());
        orderRepository.save(order);
        return order;
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerOrder get(UUID orderId) {
        return loadOrder(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerOrder> findAll() {
        return orderRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerOrder> findKitchenBoard() {
        return orderRepository.findAll().stream()
                .filter(order -> order.getStatus() == OrderStatus.PLACED
                        || order.getStatus() == OrderStatus.COOKING
                        || order.getStatus() == OrderStatus.READY)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerOrder> findHistory() {
        return orderRepository.findAll().stream()
                .filter(order -> order.getStatus() == OrderStatus.COMPLETED
                        || order.getStatus() == OrderStatus.CANCELLED)
                .toList();
    }

    private CustomerOrder loadOrder(UUID id) {
        if (id == null) {
            throw new InvalidDataException("Идентификатор заказа обязателен");
        }
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Заказ не найден"));
    }
}
