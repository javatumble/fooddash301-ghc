package com.fooddash.web.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class CreateOrderItemRequest {
    @NotNull(message = "Choose a menu item.")
    private Long menuItemId;

    @NotNull(message = "Enter a quantity.")
    @Min(value = 1, message = "Quantity must be at least 1.")
    @Max(value = 20, message = "Quantity cannot exceed 20.")
    private Integer quantity;

    public Long getMenuItemId() {
        return menuItemId;
    }

    public void setMenuItemId(Long menuItemId) {
        this.menuItemId = menuItemId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}