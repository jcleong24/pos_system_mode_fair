package com.example.pos.order;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CheckoutController {
    private final CheckoutService service;

    public CheckoutController(CheckoutService service) { this.service = service; }

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public ReceiptResponse checkout(@Valid @RequestBody CheckoutRequest request) {
        return service.checkout(request);
    }

    @GetMapping("/receipts/{receiptNumber}")
    public ReceiptResponse receipt(@PathVariable String receiptNumber) {
        return service.getReceipt(receiptNumber);
    }
}
