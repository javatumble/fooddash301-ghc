package com.fooddash.model;

import java.math.BigDecimal;

public class MenuItem {
    private final Long id;
    private final Long restaurantId;
    private final String name;
    private final String description;
    private final MenuCategory category;
    private final BigDecimal price;
    private final boolean available;

    public MenuItem(Long id, Long restaurantId, String name, String description,
                    MenuCategory category, BigDecimal price, boolean available) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.available = available;
    }

    public Long getId() {
        return id;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public MenuCategory getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return available;
    }
}