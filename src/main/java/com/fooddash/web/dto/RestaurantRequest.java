package com.fooddash.web.dto;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

public class RestaurantRequest {
    @NotBlank(message = "Enter a restaurant name.")
    @Size(min = 2, max = 80, message = "Name must be between 2 and 80 characters.")
    private String name;

    @NotBlank(message = "Enter a cuisine.")
    @Size(min = 3, max = 40, message = "Cuisine must be between 3 and 40 characters.")
    private String cuisine;

    @NotBlank(message = "Enter an address.")
    @Size(max = 150, message = "Address must be no more than 150 characters.")
    private String address;

    @Size(max = 20, message = "Phone must be no more than 20 characters.")
    private String phone;

    @NotNull(message = "Enter a minimum order amount.")
    @DecimalMin(value = "0.00", message = "Minimum order cannot be negative.")
    @Digits(integer = 10, fraction = 2, message = "Use an amount with up to two decimal places.")
    private BigDecimal minimumOrder;

    @NotNull(message = "Enter a delivery fee.")
    @DecimalMin(value = "0.00", message = "Delivery fee cannot be negative.")
    @Digits(integer = 10, fraction = 2, message = "Use an amount with up to two decimal places.")
    private BigDecimal deliveryFee;

    private Boolean acceptingOrders = true;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = trim(name);
    }

    public String getCuisine() {
        return cuisine;
    }

    public void setCuisine(String cuisine) {
        this.cuisine = trim(cuisine);
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = trim(address);
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        String normalizedPhone = trim(phone);
        this.phone = normalizedPhone == null || normalizedPhone.isEmpty() ? null : normalizedPhone;
    }

    public BigDecimal getMinimumOrder() {
        return minimumOrder;
    }

    public void setMinimumOrder(BigDecimal minimumOrder) {
        this.minimumOrder = minimumOrder;
    }

    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(BigDecimal deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public Boolean getAcceptingOrders() {
        return acceptingOrders;
    }

    public void setAcceptingOrders(Boolean acceptingOrders) {
        this.acceptingOrders = acceptingOrders;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}