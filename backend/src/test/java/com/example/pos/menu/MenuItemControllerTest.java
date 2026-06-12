package com.example.pos.menu;

import com.example.pos.menu.dto.MenuItemRequest;
import com.example.pos.menu.dto.MenuItemResponse;
import com.example.pos.shared.ApiExceptionHandler;
import com.example.pos.shared.NotFoundException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MenuItemControllerTest {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private MenuItemService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        service = mock(MenuItemService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new MenuItemController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void findAllReturnsMenuItems() throws Exception {
        OffsetDateTime now = OffsetDateTime.parse("2026-06-12T10:00:00Z");
        when(service.findAll()).thenReturn(List.of(
                new MenuItemResponse(1L, "Nasi Lemak", "Main", 890, true, now, now)
        ));

        mockMvc.perform(get("/api/menu-items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Nasi Lemak"))
                .andExpect(jsonPath("$[0].priceCents").value(890));
    }

    @Test
    void createRejectsMissingRequiredFields() throws Exception {
        mockMvc.perform(post("/api/menu-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void createReturnsCreatedMenuItem() throws Exception {
        MenuItemRequest request = new MenuItemRequest("Nasi Lemak", "Main", 890, true);
        OffsetDateTime now = OffsetDateTime.parse("2026-06-12T10:00:00Z");
        when(service.create(request)).thenReturn(
                new MenuItemResponse(1L, "Nasi Lemak", "Main", 890, true, now, now)
        );

        mockMvc.perform(post("/api/menu-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.isAvailable").value(true));
    }

    @Test
    void findByIdReturnsNotFoundError() throws Exception {
        when(service.findById(99L)).thenThrow(new NotFoundException("Menu item not found: 99"));

        mockMvc.perform(get("/api/menu-items/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Menu item not found: 99"));
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/menu-items/1"))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }
}
