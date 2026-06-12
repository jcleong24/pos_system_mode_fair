package com.example.pos.menu;

import com.example.pos.menu.dto.MenuItemRequest;
import com.example.pos.menu.dto.MenuItemResponse;
import com.example.pos.shared.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MenuItemService {
    private final MenuItemRepository repository;

    public MenuItemService(MenuItemRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> findAll() {
        return repository.findAllByOrderByCategoryAscNameAsc().stream()
                .map(MenuItemResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public MenuItemResponse findById(long id) {
        return MenuItemResponse.from(getEntity(id));
    }

    @Transactional
    public MenuItemResponse create(MenuItemRequest request) {
        MenuItem item = new MenuItem();
        apply(item, request);
        return MenuItemResponse.from(repository.save(item));
    }

    @Transactional
    public MenuItemResponse update(long id, MenuItemRequest request) {
        MenuItem item = getEntity(id);
        apply(item, request);
        return MenuItemResponse.from(repository.save(item));
    }

    @Transactional
    public void delete(long id) {
        MenuItem item = getEntity(id);
        repository.delete(item);
    }

    private MenuItem getEntity(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Menu item not found: " + id));
    }

    private void apply(MenuItem item, MenuItemRequest request) {
        item.setName(request.name().trim());
        item.setCategory(request.category().trim());
        item.setPriceCents(request.priceCents());
        item.setAvailable(request.isAvailable());
    }
}
