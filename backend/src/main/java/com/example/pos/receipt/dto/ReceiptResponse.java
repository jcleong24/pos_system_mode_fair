package com.example.pos.receipt.dto;

import com.example.pos.order.Order;
import com.example.pos.payment.Payment;
import com.example.pos.receipt.Receipt;

import java.time.OffsetDateTime;
import java.util.List;

public record ReceiptResponse(
        String receiptNumber,
        String orderNumber,
        OffsetDateTime createdAt,
        List<ReceiptItemResponse> items,
        int subtotalCents,
        int totalCents,
        int cashReceivedCents,
        int changeCents,
        String paymentStatus
) {
    public record ReceiptItemResponse(
            String itemName,
            int quantity,
            int unitPriceCents,
            int lineTotalCents
    ) {}

    public static ReceiptResponse from(Receipt receipt) {
        Order order = receipt.getOrder();
        Payment payment = order.getPayment();
        List<ReceiptItemResponse> items = order.getItems().stream()
                .map(item -> new ReceiptItemResponse(
                        item.getItemName(),
                        item.getQuantity(),
                        item.getUnitPriceCents(),
                        item.getLineTotalCents()
                ))
                .toList();

        return new ReceiptResponse(
                receipt.getReceiptNumber(),
                order.getOrderNumber(),
                receipt.getCreatedAt(),
                items,
                order.getSubtotalCents(),
                order.getTotalCents(),
                payment.getCashReceivedCents(),
                payment.getChangeCents(),
                payment.getStatus().name()
        );
    }
}
