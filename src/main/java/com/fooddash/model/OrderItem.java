package com.fooddash.model;

import java.math.BigDecimal;

public class OrderItem {
    private final Long id;
    private final Long menuItemId;
    private final String name;
    private final int quantity;
    private final BigDecimal unitPrice;

    public OrderItem(Long id, Long menuItemId, String name, int quantity, BigDecimal unitPrice) {
        this.id = id;
        this.menuItemId = menuItemId;
        this.name = name;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Long getId() {
        return id;
    }

    public Long getMenuItemId() {
        return menuItemId;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
}