package com.fooddash.web;

import com.fooddash.model.FoodOrder;
import com.fooddash.web.AuthSessionAttributes;
import com.fooddash.model.AuthenticatedUser;
import com.fooddash.model.UserRole;
import com.fooddash.service.OrderService;
import com.fooddash.web.dto.CreateOrderRequest;
import com.fooddash.web.dto.UpdateOrderStatusRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<FoodOrder> placeOrder(
            @Valid @RequestBody CreateOrderRequest request,
            @SessionAttribute(AuthSessionAttributes.USER) AuthenticatedUser user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.placeOrder(request, user.getCustomerId()));
    }

    @GetMapping
    public ResponseEntity<List<FoodOrder>> getOrders(
            @SessionAttribute(AuthSessionAttributes.USER) AuthenticatedUser user) {
        if (user.getRole() == UserRole.CUSTOMER) {
            return ResponseEntity.ok(orderService.findOrdersForCustomer(user.getCustomerId()));
        }
        return ResponseEntity.ok(orderService.findAllOrders());
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<FoodOrder> cancelOrder(
            @PathVariable Long orderId,
            @SessionAttribute(AuthSessionAttributes.USER) AuthenticatedUser user) {
        return ResponseEntity.ok(orderService.cancelOrder(
                orderId,
                user.getCustomerId(),
                user.getRole() == UserRole.ADMIN));
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<FoodOrder> advanceStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        return ResponseEntity.ok(orderService.advanceStatus(orderId, request.getStatus()));
    }
}