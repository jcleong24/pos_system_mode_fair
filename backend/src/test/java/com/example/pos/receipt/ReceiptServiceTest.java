package com.example.pos.receipt;

import com.example.pos.order.Order;
import com.example.pos.order.OrderItem;
import com.example.pos.order.OrderStatus;
import com.example.pos.payment.Payment;
import com.example.pos.payment.PaymentMethod;
import com.example.pos.payment.PaymentStatus;
import com.example.pos.receipt.dto.ReceiptResponse;
import com.example.pos.shared.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReceiptServiceTest {
    @Mock
    private ReceiptRepository receiptRepository;

    private ReceiptService receiptService;

    @BeforeEach
    void setUp() {
        receiptService = new ReceiptService(receiptRepository);
    }

    @Test
    void findByReceiptNumberReturnsStoredSnapshot() {
        Receipt receipt = paidReceipt();
        when(receiptRepository.findByReceiptNumber("RCP-1")).thenReturn(Optional.of(receipt));

        ReceiptResponse response = receiptService.findByReceiptNumber("RCP-1");

        assertThat(response.receiptNumber()).isEqualTo("RCP-1");
        assertThat(response.orderNumber()).isEqualTo("ORD-1");
        assertThat(response.items()).hasSize(1);
        assertThat(response.items().getFirst().itemName()).isEqualTo("Nasi Lemak");
        assertThat(response.totalCents()).isEqualTo(890);
        assertThat(response.cashReceivedCents()).isEqualTo(1000);
        assertThat(response.changeCents()).isEqualTo(110);
        assertThat(response.paymentStatus()).isEqualTo("COMPLETED");
    }

    @Test
    void findByReceiptNumberRejectsUnknownReceipt() {
        when(receiptRepository.findByReceiptNumber("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> receiptService.findByReceiptNumber("missing"))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Receipt not found: missing");
    }

    private Receipt paidReceipt() {
        Order order = new Order();
        order.setOrderNumber("ORD-1");
        order.setSubtotalCents(890);
        order.setTotalCents(890);
        order.setStatus(OrderStatus.PAID);

        OrderItem item = new OrderItem();
        item.setItemName("Nasi Lemak");
        item.setQuantity(1);
        item.setUnitPriceCents(890);
        item.setLineTotalCents(890);
        order.addItem(item);

        Payment payment = new Payment();
        payment.setMethod(PaymentMethod.CASH);
        payment.setCashReceivedCents(1000);
        payment.setChangeCents(110);
        payment.setStatus(PaymentStatus.COMPLETED);
        order.setPayment(payment);

        Receipt receipt = new Receipt();
        receipt.setReceiptNumber("RCP-1");
        order.setReceipt(receipt);
        return receipt;
    }
}
