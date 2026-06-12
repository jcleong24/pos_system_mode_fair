package com.example.pos.order;

import com.example.pos.menu.MenuItem;
import com.example.pos.menu.MenuItemRepository;
import com.example.pos.shared.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class CheckoutService {
    private static final DateTimeFormatter NUMBER_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private final MenuItemRepository menuItemRepository;
    private final OrderRepository orderRepository;
    private final ReceiptRepository receiptRepository;
    private final Clock clock;

    public CheckoutService(MenuItemRepository menuItemRepository, OrderRepository orderRepository,
                           ReceiptRepository receiptRepository) {
        this(menuItemRepository, orderRepository, receiptRepository, Clock.systemUTC());
    }

    CheckoutService(MenuItemRepository menuItemRepository, OrderRepository orderRepository,
                    ReceiptRepository receiptRepository, Clock clock) {
        this.menuItemRepository = menuItemRepository;
        this.orderRepository = orderRepository;
        this.receiptRepository = receiptRepository;
        this.clock = clock;
    }

    @Transactional
    public ReceiptResponse checkout(CheckoutRequest request) {
        Set<Long> uniqueIds = new HashSet<>();
        for (CheckoutRequest.CheckoutItemRequest item : request.items()) {
            if (!uniqueIds.add(item.menuItemId())) {
                throw new BadRequestException("Duplicate menu item in checkout request: " + item.menuItemId());
            }
        }

        List<MenuItem> menuItems = menuItemRepository.findAllById(uniqueIds);
        if (menuItems.size() != uniqueIds.size()) {
            throw new BadRequestException("One or more menu items no longer exist");
        }

        Order order = new Order();
        order.setOrderNumber(newNumber("ORD"));
        order.setStatus(OrderStatus.PENDING);

        int subtotal = 0;
        for (CheckoutRequest.CheckoutItemRequest requested : request.items()) {
            MenuItem menuItem = menuItems.stream()
                    .filter(item -> item.getId().equals(requested.menuItemId()))
                    .findFirst()
                    .orElseThrow();
            if (!menuItem.isAvailable()) {
                throw new BadRequestException(menuItem.getName() + " is currently unavailable");
            }

            int lineTotal;
            try {
                lineTotal = Math.multiplyExact(menuItem.getPriceCents(), requested.quantity());
                subtotal = Math.addExact(subtotal, lineTotal);
            } catch (ArithmeticException exception) {
                throw new BadRequestException("Order amount is too large");
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setMenuItem(menuItem);
            orderItem.setItemName(menuItem.getName());
            orderItem.setQuantity(requested.quantity());
            orderItem.setUnitPriceCents(menuItem.getPriceCents());
            orderItem.setLineTotalCents(lineTotal);
            order.addItem(orderItem);
        }

        order.setSubtotalCents(subtotal);
        order.setTotalCents(subtotal);
        if (request.cashReceivedCents() < subtotal) {
            throw new BadRequestException("Cash received must be greater than or equal to the total amount");
        }

        Payment payment = new Payment();
        payment.setMethod(PaymentMethod.CASH);
        payment.setCashReceivedCents(request.cashReceivedCents());
        payment.setChangeCents(request.cashReceivedCents() - subtotal);
        payment.setStatus(PaymentStatus.COMPLETED);
        order.setPayment(payment);

        Receipt receipt = new Receipt();
        receipt.setReceiptNumber(newNumber("RCP"));
        order.setReceipt(receipt);
        order.setStatus(OrderStatus.PAID);

        Order saved = orderRepository.save(order);
        return ReceiptResponse.from(saved.getReceipt());
    }

    @Transactional(readOnly = true)
    public ReceiptResponse getReceipt(String receiptNumber) {
        Receipt receipt = receiptRepository.findByReceiptNumber(receiptNumber)
                .orElseThrow(() -> new com.example.pos.shared.NotFoundException("Receipt not found: " + receiptNumber));
        return ReceiptResponse.from(receipt);
    }

    private String newNumber(String prefix) {
        String timestamp = LocalDateTime.now(clock).format(NUMBER_TIME);
        int suffix = ThreadLocalRandom.current().nextInt(1000, 10000);
        return prefix + "-" + timestamp + "-" + suffix;
    }
}
