package com.fooddash.service;

import com.fooddash.model.MenuCategory;
import com.fooddash.model.MenuItem;
import com.fooddash.repository.RestaurantRepository;
import com.fooddash.repository.MenuItemRepository;
import com.fooddash.web.dto.MenuItemRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuItemService {
    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    public MenuItemService(MenuItemRepository menuItemRepository, RestaurantRepository restaurantRepository) {
        this.menuItemRepository = menuItemRepository;
        this.restaurantRepository = restaurantRepository;
    }

    public List<MenuItem> findByRestaurantId(Long restaurantId, MenuCategory category) {
        return menuItemRepository.findByRestaurantId(restaurantId, category);
    }

    public MenuItem create(Long restaurantId, MenuItemRequest request) {
        requireRestaurant(restaurantId);
        return menuItemRepository.insert(toMenuItem(null, restaurantId, request));
    }

    public MenuItem update(Long restaurantId, Long menuItemId, MenuItemRequest request) {
        requireRestaurant(restaurantId);
        if (menuItemRepository.findByIdAndRestaurantId(menuItemId, restaurantId).isEmpty()) {
            throw new ResourceNotFoundException("Menu item was not found.");
        }
        MenuItem updated = toMenuItem(menuItemId, restaurantId, request);
        if (!menuItemRepository.update(updated)) {
            throw new ResourceNotFoundException("Menu item was not found.");
        }
        return updated;
    }

    public boolean deleteOrDeactivate(Long restaurantId, Long menuItemId) {
        requireRestaurant(restaurantId);
        if (menuItemRepository.findByIdAndRestaurantId(menuItemId, restaurantId).isEmpty()) {
            throw new ResourceNotFoundException("Menu item was not found.");
        }
        if (menuItemRepository.hasOrders(menuItemId)) {
            menuItemRepository.deactivate(menuItemId, restaurantId);
            return true;
        }
        menuItemRepository.deleteById(menuItemId, restaurantId);
        return false;
    }

    private void requireRestaurant(Long restaurantId) {
        if (restaurantRepository.findById(restaurantId).isEmpty()) {
            throw new ResourceNotFoundException("Restaurant was not found.");
        }
    }

    private MenuItem toMenuItem(Long id, Long restaurantId, MenuItemRequest request) {
        return new MenuItem(
                id,
                restaurantId,
                request.getName(),
                request.getDescription(),
                request.getCategory(),
                request.getPrice(),
                request.getAvailable() == null || request.getAvailable());
    }
}