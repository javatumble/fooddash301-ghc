package com.fooddash.service;

import com.fooddash.model.FoodOrder;
import com.fooddash.model.MenuItem;
import com.fooddash.model.OrderItem;
import com.fooddash.model.OrderStatus;
import com.fooddash.model.Restaurant;
import com.fooddash.repository.MenuItemRepository;
import com.fooddash.repository.OrderRepository;
import com.fooddash.repository.RestaurantRepository;
import com.fooddash.web.dto.CreateOrderItemRequest;
import com.fooddash.web.dto.CreateOrderRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    public OrderService(OrderRepository orderRepository,
                        RestaurantRepository restaurantRepository,
                        MenuItemRepository menuItemRepository) {
        this.orderRepository = orderRepository;
        this.restaurantRepository = restaurantRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Transactional
    public FoodOrder placeOrder(CreateOrderRequest request, Long customerId) {
        if (!orderRepository.customerExists(customerId)) {
            throw new ResourceNotFoundException("Customer was not found.");
        }
        Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant was not found."));
        if (!restaurant.isAcceptingOrders()) {
            throw new OrderRuleException("This restaurant is closed and cannot accept orders.");
        }

        Set<Long> menuItemIds = new HashSet<>();
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CreateOrderItemRequest requestedItem : request.getItems()) {
            if (!menuItemIds.add(requestedItem.getMenuItemId())) {
                throw new OrderRuleException("Each menu item can appear only once in the cart.");
            }
            MenuItem menuItem = menuItemRepository
                    .findByIdAndRestaurantId(requestedItem.getMenuItemId(), restaurant.getId())
                    .orElseThrow(() -> new OrderRuleException(
                            "Every cart item must belong to the selected restaurant."));
            if (!menuItem.isAvailable()) {
                throw new OrderRuleException(menuItem.getName() + " is no longer available.");
            }

            int quantity = requestedItem.getQuantity();
            BigDecimal unitPrice = menuItem.getPrice();
            subtotal = subtotal.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
            orderItems.add(new OrderItem(null, menuItem.getId(), menuItem.getName(), quantity, unitPrice));
        }
        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        if (subtotal.compareTo(restaurant.getMinimumOrder()) < 0) {
            throw new OrderRuleException(
                    "The order subtotal must be at least $" + restaurant.getMinimumOrder().toPlainString() + ".");
        }

        BigDecimal deliveryFee = restaurant.getDeliveryFee().setScale(2, RoundingMode.HALF_UP);
        FoodOrder order = new FoodOrder(
                null,
                customerId,
                restaurant.getId(),
                restaurant.getName(),
                OrderStatus.PLACED,
                request.getDeliveryAddress(),
                subtotal,
                deliveryFee,
                subtotal.add(deliveryFee).setScale(2, RoundingMode.HALF_UP),
                request.getNotes(),
                null,
                orderItems);
        return orderRepository.insert(order);
    }

    @Transactional(readOnly = true)
    public List<FoodOrder> findOrdersForCustomer(Long customerId) {
        if (!orderRepository.customerExists(customerId)) {
            throw new ResourceNotFoundException("Customer was not found.");
        }
        return orderRepository.findAllByCustomerId(customerId);
    }

    @Transactional(readOnly = true)
    public List<FoodOrder> findAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional
    public FoodOrder cancelOrder(Long orderId, Long customerId, boolean administrator) {
        FoodOrder order = (administrator
                ? orderRepository.findById(orderId)
                : orderRepository.findByIdAndCustomerId(orderId, customerId))
                .orElseThrow(() -> new ResourceNotFoundException("Order was not found."));
        if (order.getStatus() != OrderStatus.PLACED) {
            throw new OrderRuleException("Only orders that are still placed can be cancelled.");
        }
        boolean cancelled = administrator
                ? orderRepository.cancelPlacedOrder(orderId)
                : orderRepository.cancelPlacedOrder(orderId, customerId);
        if (!cancelled) {
            throw new OrderRuleException("The order status changed and it can no longer be cancelled.");
        }
        return (administrator
                ? orderRepository.findById(orderId)
                : orderRepository.findByIdAndCustomerId(orderId, customerId))
                .orElseThrow(() -> new ResourceNotFoundException("Order was not found."));
    }

    @Transactional
    public FoodOrder advanceStatus(Long orderId, OrderStatus requestedStatus) {
        FoodOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order was not found."));
        OrderStatus expectedStatus = switch (order.getStatus()) {
            case PLACED -> OrderStatus.PREPARING;
            case PREPARING -> OrderStatus.OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY -> OrderStatus.DELIVERED;
            default -> null;
        };
        if (expectedStatus == null || requestedStatus != expectedStatus) {
            throw new OrderRuleException("Order status must advance exactly one step without skipping or reversing.");
        }
        if (!orderRepository.advanceStatus(orderId, order.getStatus(), requestedStatus)) {
            throw new OrderRuleException("The order status changed; reload and try again.");
        }
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order was not found."));
    }
}