package com.fooddash.web;

import com.fooddash.model.MenuCategory;
import com.fooddash.model.MenuItem;
import com.fooddash.service.MenuItemService;
import com.fooddash.web.dto.MenuItemRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.validation.Valid;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/menu-items")
public class MenuItemController {
    private final MenuItemService menuItemService;

    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    @GetMapping
    public ResponseEntity<List<MenuItem>> getMenuItems(
            @PathVariable Long restaurantId,
            @RequestParam(required = false) MenuCategory category) {
        return ResponseEntity.ok(menuItemService.findByRestaurantId(restaurantId, category));
    }

    @PostMapping
    public ResponseEntity<MenuItem> createMenuItem(
            @PathVariable Long restaurantId,
            @Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(menuItemService.create(restaurantId, request));
    }

    @PutMapping("/{menuItemId}")
    public ResponseEntity<MenuItem> updateMenuItem(
            @PathVariable Long restaurantId,
            @PathVariable Long menuItemId,
            @Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.ok(menuItemService.update(restaurantId, menuItemId, request));
    }

    @DeleteMapping("/{menuItemId}")
    public ResponseEntity<Map<String, Object>> deleteMenuItem(
            @PathVariable Long restaurantId,
            @PathVariable Long menuItemId) {
        boolean deactivated = menuItemService.deleteOrDeactivate(restaurantId, menuItemId);
        return ResponseEntity.ok(Map.of(
                "deactivated", deactivated,
                "message", deactivated
                        ? "This item appears in past orders and was made unavailable instead of deleted."
                        : "Menu item deleted."));
    }
}