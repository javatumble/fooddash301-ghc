package com.fooddash.model;

import java.math.BigDecimal;

public class Restaurant {
    private final Long id;
    private final String name;
    private final String cuisine;
    private final String address;
    private final String phone;
    private final BigDecimal minimumOrder;
    private final BigDecimal deliveryFee;
    private final boolean acceptingOrders;

    public Restaurant(Long id, String name, String cuisine, String address, String phone,
                      BigDecimal minimumOrder, BigDecimal deliveryFee, boolean acceptingOrders) {
        this.id = id;
        this.name = name;
        this.cuisine = cuisine;
        this.address = address;
        this.phone = phone;
        this.minimumOrder = minimumOrder;
        this.deliveryFee = deliveryFee;
        this.acceptingOrders = acceptingOrders;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCuisine() {
        return cuisine;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public BigDecimal getMinimumOrder() {
        return minimumOrder;
    }

    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public boolean isAcceptingOrders() {
        return acceptingOrders;
    }
}