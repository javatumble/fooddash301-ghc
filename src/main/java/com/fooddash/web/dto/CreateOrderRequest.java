package com.fooddash.web.dto;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

public class CreateOrderRequest {
    @NotNull(message = "Choose a restaurant.")
    private Long restaurantId;

    @NotBlank(message = "Enter a delivery address.")
    @Size(min = 5, max = 200, message = "Delivery address must be between 5 and 200 characters.")
    private String deliveryAddress;

    @Size(max = 250, message = "Notes must be no more than 250 characters.")
    private String notes;

    @NotEmpty(message = "Add at least one menu item.")
    @Valid
    private List<CreateOrderItemRequest> items;

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress == null ? null : deliveryAddress.trim();
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null || notes.isBlank() ? null : notes.trim();
    }

    public List<CreateOrderItemRequest> getItems() {
        return items;
    }

    public void setItems(List<CreateOrderItemRequest> items) {
        this.items = items;
    }
}