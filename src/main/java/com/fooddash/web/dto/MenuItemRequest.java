package com.fooddash.web.dto;

import com.fooddash.model.MenuCategory;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

public class MenuItemRequest {
    @NotBlank(message = "Enter a menu item name.")
    @Size(min = 2, max = 80, message = "Name must be between 2 and 80 characters.")
    private String name;

    @Size(max = 250, message = "Description must be no more than 250 characters.")
    private String description;

    @NotNull(message = "Choose a category.")
    private MenuCategory category;

    @NotNull(message = "Enter a price.")
    @DecimalMin(value = "0.01", message = "Price must be at least 0.01.")
    @Digits(integer = 10, fraction = 2, message = "Use a price with up to two decimal places.")
    private BigDecimal price;

    private Boolean available = true;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null || description.isBlank() ? null : description.trim();
    }

    public MenuCategory getCategory() {
        return category;
    }

    public void setCategory(MenuCategory category) {
        this.category = category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }
}