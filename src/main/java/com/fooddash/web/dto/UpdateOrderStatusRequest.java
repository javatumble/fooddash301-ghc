package com.fooddash.web.dto;

import com.fooddash.model.OrderStatus;
import javax.validation.constraints.NotNull;

public class UpdateOrderStatusRequest {
    @NotNull(message = "Choose the next order status.")
    private OrderStatus status;

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}