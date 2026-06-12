package com.example.pos.checkout;

import com.example.pos.checkout.dto.CheckoutRequest;
import com.example.pos.receipt.dto.ReceiptResponse;
import com.example.pos.shared.ApiExceptionHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CheckoutControllerTest {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private CheckoutService checkoutService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        checkoutService = mock(CheckoutService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new CheckoutController(checkoutService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void checkoutRejectsEmptyRequest() throws Exception {
        mockMvc.perform(post("/api/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void checkoutRejectsZeroQuantity() throws Exception {
        String body = """
                {
                  "items": [{"menuItemId": 1, "quantity": 0}],
                  "cashReceivedCents": 1000
                }
                """;

        mockMvc.perform(post("/api/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void checkoutReturnsCreatedReceipt() throws Exception {
        CheckoutRequest request = new CheckoutRequest(
                List.of(new CheckoutRequest.CheckoutItemRequest(1L, 1)),
                1000
        );
        ReceiptResponse response = new ReceiptResponse(
                "RCP-1",
                "ORD-1",
                OffsetDateTime.parse("2026-06-12T08:00:00Z"),
                List.of(new ReceiptResponse.ReceiptItemResponse("Nasi Lemak", 1, 890, 890)),
                890,
                890,
                1000,
                110,
                "COMPLETED"
        );
        when(checkoutService.checkout(request)).thenReturn(response);

        mockMvc.perform(post("/api/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.receiptNumber").value("RCP-1"))
                .andExpect(jsonPath("$.totalCents").value(890))
                .andExpect(jsonPath("$.changeCents").value(110));
    }
}
