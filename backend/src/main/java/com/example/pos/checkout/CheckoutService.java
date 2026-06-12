package com.example.pos.checkout;

import com.example.pos.checkout.dto.CheckoutRequest;
import com.example.pos.menu.MenuItem;
import com.example.pos.menu.MenuItemRepository;
import com.example.pos.order.Order;
import com.example.pos.order.OrderItem;
import com.example.pos.order.OrderRepository;
import com.example.pos.order.OrderStatus;
import com.example.pos.payment.Payment;
import com.example.pos.payment.PaymentMethod;
import com.example.pos.payment.PaymentStatus;
import com.example.pos.receipt.Receipt;
import com.example.pos.receipt.dto.ReceiptResponse;
import com.example.pos.shared.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CheckoutService {
    private static final DateTimeFormatter NUMBER_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final MenuItemRepository menuItemRepository;
    private final OrderRepository orderRepository;
    private final Clock clock;

    public CheckoutService(MenuItemRepository menuItemRepository, OrderRepository orderRepository, Clock clock) {
        this.menuItemRepository = menuItemRepository;
        this.orderRepository = orderRepository;
        this.clock = clock;
    }

    @Transactional
    public ReceiptResponse checkout(CheckoutRequest request) {
        Set<Long> menuItemIds = validateUniqueMenuItems(request.items());
        Map<Long, MenuItem> menuItemsById = loadMenuItems(menuItemIds);

        Order order = createPendingOrder();
        int subtotalCents = addOrderItems(order, request.items(), menuItemsById);
        validateCashReceived(request.cashReceivedCents(), subtotalCents);

        order.setSubtotalCents(subtotalCents);
        order.setTotalCents(subtotalCents);
        order.setPayment(createCompletedPayment(request.cashReceivedCents(), subtotalCents));
        order.setReceipt(createReceipt());
        order.setStatus(OrderStatus.PAID);

        Order savedOrder = orderRepository.save(order);
        return ReceiptResponse.from(savedOrder.getReceipt());
    }

    private Set<Long> validateUniqueMenuItems(List<CheckoutRequest.CheckoutItemRequest> requestedItems) {
        Set<Long> menuItemIds = new HashSet<>();
        for (CheckoutRequest.CheckoutItemRequest requestedItem : requestedItems) {
            if (!menuItemIds.add(requestedItem.menuItemId())) {
                throw new BadRequestException(
                        "Duplicate menu item in checkout request: " + requestedItem.menuItemId()
                );
            }
        }
        return menuItemIds;
    }

    private Map<Long, MenuItem> loadMenuItems(Set<Long> menuItemIds) {
        Map<Long, MenuItem> menuItemsById = menuItemRepository.findAllById(menuItemIds).stream()
                .collect(Collectors.toMap(MenuItem::getId, Function.identity()));
        if (menuItemsById.size() != menuItemIds.size()) {
            throw new BadRequestException("One or more menu items no longer exist");
        }
        return menuItemsById;
    }

    private Order createPendingOrder() {
        Order order = new Order();
        order.setOrderNumber(generateNumber("ORD"));
        order.setStatus(OrderStatus.PENDING);
        return order;
    }

    private int addOrderItems(
            Order order,
            List<CheckoutRequest.CheckoutItemRequest> requestedItems,
            Map<Long, MenuItem> menuItemsById
    ) {
        int subtotalCents = 0;
        for (CheckoutRequest.CheckoutItemRequest requestedItem : requestedItems) {
            MenuItem menuItem = menuItemsById.get(requestedItem.menuItemId());
            if (!menuItem.isAvailable()) {
                throw new BadRequestException(menuItem.getName() + " is currently unavailable");
            }

            int lineTotalCents = calculateLineTotal(menuItem.getPriceCents(), requestedItem.quantity());
            try {
                subtotalCents = Math.addExact(subtotalCents, lineTotalCents);
            } catch (ArithmeticException exception) {
                throw new BadRequestException("Order amount is too large");
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setMenuItem(menuItem);
            orderItem.setItemName(menuItem.getName());
            orderItem.setQuantity(requestedItem.quantity());
            orderItem.setUnitPriceCents(menuItem.getPriceCents());
            orderItem.setLineTotalCents(lineTotalCents);
            order.addItem(orderItem);
        }
        return subtotalCents;
    }

    private int calculateLineTotal(int unitPriceCents, int quantity) {
        try {
            return Math.multiplyExact(unitPriceCents, quantity);
        } catch (ArithmeticException exception) {
            throw new BadRequestException("Order amount is too large");
        }
    }

    private void validateCashReceived(int cashReceivedCents, int totalCents) {
        if (cashReceivedCents < totalCents) {
            throw new BadRequestException("Cash received must be greater than or equal to the total amount");
        }
    }

    private Payment createCompletedPayment(int cashReceivedCents, int totalCents) {
        Payment payment = new Payment();
        payment.setMethod(PaymentMethod.CASH);
        payment.setCashReceivedCents(cashReceivedCents);
        payment.setChangeCents(cashReceivedCents - totalCents);
        payment.setStatus(PaymentStatus.COMPLETED);
        return payment;
    }

    private Receipt createReceipt() {
        Receipt receipt = new Receipt();
        receipt.setReceiptNumber(generateNumber("RCP"));
        return receipt;
    }

    private String generateNumber(String prefix) {
        String timestamp = LocalDateTime.now(clock).format(NUMBER_TIME);
        int suffix = ThreadLocalRandom.current().nextInt(1000, 10000);
        return prefix + "-" + timestamp + "-" + suffix;
    }
}
