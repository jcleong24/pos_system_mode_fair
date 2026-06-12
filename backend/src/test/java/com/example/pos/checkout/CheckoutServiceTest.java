package com.example.pos.checkout;

import com.example.pos.checkout.dto.CheckoutRequest;
import com.example.pos.menu.MenuItem;
import com.example.pos.menu.MenuItemRepository;
import com.example.pos.order.Order;
import com.example.pos.order.OrderRepository;
import com.example.pos.order.OrderStatus;
import com.example.pos.payment.PaymentMethod;
import com.example.pos.payment.PaymentStatus;
import com.example.pos.receipt.dto.ReceiptResponse;
import com.example.pos.shared.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {
    @Mock
    private MenuItemRepository menuItemRepository;

    @Mock
    private OrderRepository orderRepository;

    private CheckoutService checkoutService;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-06-12T08:00:00Z"), ZoneOffset.UTC);
        checkoutService = new CheckoutService(menuItemRepository, orderRepository, fixedClock);
    }

    @Test
    void checkoutCalculatesTotalsAndChangeFromDatabasePrices() {
        MenuItem nasiLemak = menuItem(1L, "Nasi Lemak", 890, true);
        MenuItem tehTarik = menuItem(4L, "Teh Tarik", 320, true);
        when(menuItemRepository.findAllById(any())).thenReturn(List.of(nasiLemak, tehTarik));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReceiptResponse response = checkoutService.checkout(request(2500,
                new CheckoutRequest.CheckoutItemRequest(1L, 2),
                new CheckoutRequest.CheckoutItemRequest(4L, 1)
        ));

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(orderCaptor.capture());
        Order savedOrder = orderCaptor.getValue();

        assertThat(savedOrder.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(savedOrder.getSubtotalCents()).isEqualTo(2100);
        assertThat(savedOrder.getTotalCents()).isEqualTo(2100);
        assertThat(savedOrder.getItems()).hasSize(2);
        assertThat(savedOrder.getItems().getFirst().getItemName()).isEqualTo("Nasi Lemak");
        assertThat(savedOrder.getItems().getFirst().getLineTotalCents()).isEqualTo(1780);
        assertThat(savedOrder.getPayment().getMethod()).isEqualTo(PaymentMethod.CASH);
        assertThat(savedOrder.getPayment().getStatus()).isEqualTo(PaymentStatus.COMPLETED);
        assertThat(savedOrder.getPayment().getChangeCents()).isEqualTo(400);
        assertThat(response.totalCents()).isEqualTo(2100);
        assertThat(response.changeCents()).isEqualTo(400);
        assertThat(response.receiptNumber()).startsWith("RCP-20260612080000-");
        assertThat(response.orderNumber()).startsWith("ORD-20260612080000-");
    }

    @Test
    void checkoutRejectsInsufficientCashBeforeSaving() {
        when(menuItemRepository.findAllById(any()))
                .thenReturn(List.of(menuItem(1L, "Nasi Lemak", 890, true)));

        assertThatThrownBy(() -> checkoutService.checkout(request(800,
                new CheckoutRequest.CheckoutItemRequest(1L, 1))))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Cash received must be greater than or equal to the total amount");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void checkoutRejectsUnavailableItem() {
        when(menuItemRepository.findAllById(any()))
                .thenReturn(List.of(menuItem(1L, "Nasi Lemak", 890, false)));

        assertThatThrownBy(() -> checkoutService.checkout(request(1000,
                new CheckoutRequest.CheckoutItemRequest(1L, 1))))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Nasi Lemak is currently unavailable");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void checkoutRejectsMissingMenuItem() {
        when(menuItemRepository.findAllById(any())).thenReturn(List.of());

        assertThatThrownBy(() -> checkoutService.checkout(request(1000,
                new CheckoutRequest.CheckoutItemRequest(99L, 1))))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("One or more menu items no longer exist");
    }

    @Test
    void checkoutRejectsDuplicateMenuItemLines() {
        assertThatThrownBy(() -> checkoutService.checkout(request(2000,
                new CheckoutRequest.CheckoutItemRequest(1L, 1),
                new CheckoutRequest.CheckoutItemRequest(1L, 1))))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Duplicate menu item in checkout request: 1");

        verify(menuItemRepository, never()).findAllById(any());
    }

    @Test
    void checkoutRejectsAmountOverflow() {
        when(menuItemRepository.findAllById(any()))
                .thenReturn(List.of(menuItem(1L, "Large Order", Integer.MAX_VALUE, true)));

        assertThatThrownBy(() -> checkoutService.checkout(request(Integer.MAX_VALUE,
                new CheckoutRequest.CheckoutItemRequest(1L, 2))))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Order amount is too large");
    }

    private CheckoutRequest request(
            int cashReceivedCents,
            CheckoutRequest.CheckoutItemRequest... items
    ) {
        return new CheckoutRequest(List.of(items), cashReceivedCents);
    }

    private MenuItem menuItem(long id, String name, int priceCents, boolean available) {
        MenuItem item = new MenuItem();
        ReflectionTestUtils.setField(item, "id", id);
        item.setName(name);
        item.setCategory("Test");
        item.setPriceCents(priceCents);
        item.setAvailable(available);
        return item;
    }
}
