package com.fooddash.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class FoodOrder {
    private final Long id;
    private final Long customerId;
    private final Long restaurantId;
    private final String restaurantName;
    private final OrderStatus status;
    private final String deliveryAddress;
    private final BigDecimal subtotal;
    private final BigDecimal deliveryFee;
    private final BigDecimal totalAmount;
    private final String notes;
    private final LocalDateTime placedAt;
    private final List<OrderItem> items;

    public FoodOrder(Long id, Long customerId, Long restaurantId, String restaurantName,
                     OrderStatus status, String deliveryAddress, BigDecimal subtotal,
                     BigDecimal deliveryFee, BigDecimal totalAmount, String notes,
                     LocalDateTime placedAt, List<OrderItem> items) {
        this.id = id;
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.status = status;
        this.deliveryAddress = deliveryAddress;
        this.subtotal = subtotal;
        this.deliveryFee = deliveryFee;
        this.totalAmount = totalAmount;
        this.notes = notes;
        this.placedAt = placedAt;
        this.items = List.copyOf(items);
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getPlacedAt() {
        return placedAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }
}