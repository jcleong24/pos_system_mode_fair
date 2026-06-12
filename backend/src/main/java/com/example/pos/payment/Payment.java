package com.example.pos.payment;

import com.example.pos.order.Order;
import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentMethod method;

    @Column(name = "cash_received_cents", nullable = false)
    private int cashReceivedCents;

    @Column(name = "change_cents", nullable = false)
    private int changeCents;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void onCreate() {
        createdAt = OffsetDateTime.now();
    }

    public void setOrder(Order order) { this.order = order; }
    public PaymentMethod getMethod() { return method; }
    public void setMethod(PaymentMethod method) { this.method = method; }
    public int getCashReceivedCents() { return cashReceivedCents; }
    public void setCashReceivedCents(int cashReceivedCents) { this.cashReceivedCents = cashReceivedCents; }
    public int getChangeCents() { return changeCents; }
    public void setChangeCents(int changeCents) { this.changeCents = changeCents; }
    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }
}
