package com.example.pos.menu;

import com.example.pos.menu.dto.MenuItemRequest;
import com.example.pos.menu.dto.MenuItemResponse;
import com.example.pos.shared.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MenuItemServiceTest {
    @Mock
    private MenuItemRepository repository;

    private MenuItemService service;

    @BeforeEach
    void setUp() {
        service = new MenuItemService(repository);
    }

    @Test
    void findAllMapsRepositoryEntitiesToResponses() {
        MenuItem item = menuItem("Nasi Lemak", "Main", 890, true);
        when(repository.findAllByOrderByCategoryAscNameAsc()).thenReturn(List.of(item));

        List<MenuItemResponse> result = service.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().name()).isEqualTo("Nasi Lemak");
        assertThat(result.getFirst().priceCents()).isEqualTo(890);
    }

    @Test
    void createTrimsTextBeforeSaving() {
        when(repository.save(any(MenuItem.class))).thenAnswer(invocation -> invocation.getArgument(0));
        MenuItemRequest request = new MenuItemRequest("  Nasi Lemak  ", "  Main  ", 890, true);

        MenuItemResponse result = service.create(request);

        assertThat(result.name()).isEqualTo("Nasi Lemak");
        assertThat(result.category()).isEqualTo("Main");
        assertThat(result.priceCents()).isEqualTo(890);
    }

    @Test
    void updateChangesExistingEntity() {
        MenuItem item = menuItem("Teh Tarik", "Beverage", 320, true);
        when(repository.findById(10L)).thenReturn(Optional.of(item));
        when(repository.save(item)).thenReturn(item);

        MenuItemResponse result = service.update(
                10L,
                new MenuItemRequest("Iced Teh Tarik", "Beverage", 380, false)
        );

        assertThat(result.name()).isEqualTo("Iced Teh Tarik");
        assertThat(result.priceCents()).isEqualTo(380);
        assertThat(result.isAvailable()).isFalse();
    }

    @Test
    void deleteRejectsUnknownMenuItem() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Menu item not found: 99");
    }

    @Test
    void deleteRemovesExistingMenuItem() {
        MenuItem item = menuItem("Curry Puff", "Snack", 250, true);
        when(repository.findById(3L)).thenReturn(Optional.of(item));

        service.delete(3L);

        verify(repository).delete(item);
    }

    private MenuItem menuItem(String name, String category, int priceCents, boolean available) {
        MenuItem item = new MenuItem();
        item.setName(name);
        item.setCategory(category);
        item.setPriceCents(priceCents);
        item.setAvailable(available);
        return item;
    }
}
