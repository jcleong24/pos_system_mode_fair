package com.example.pos.receipt;

import com.example.pos.receipt.dto.ReceiptResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/receipts")
public class ReceiptController {
    private final ReceiptService receiptService;

    public ReceiptController(ReceiptService receiptService) {
        this.receiptService = receiptService;
    }

    @GetMapping("/{receiptNumber}")
    public ReceiptResponse findByReceiptNumber(@PathVariable String receiptNumber) {
        return receiptService.findByReceiptNumber(receiptNumber);
    }
}
