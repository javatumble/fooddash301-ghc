package com.fooddash.repository;

import com.fooddash.model.FoodOrder;
import com.fooddash.model.OrderItem;
import com.fooddash.model.OrderStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderRepository {
    private static final String ORDER_SELECT =
            "SELECT o.id, o.customer_id, o.restaurant_id, r.name AS restaurant_name, o.status, "
                    + "o.delivery_address, o.subtotal, o.delivery_fee, o.total_amount, o.notes, o.placed_at "
                    + "FROM orders o JOIN restaurants r ON r.id = o.restaurant_id ";

    private final JdbcTemplate jdbcTemplate;

    public OrderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean customerExists(Long customerId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM customers WHERE id = ?", Integer.class, customerId);
        return count != null && count > 0;
    }

    public FoodOrder insert(FoodOrder order) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            var statement = connection.prepareStatement(
                    "INSERT INTO orders (customer_id, restaurant_id, status, delivery_address, subtotal, "
                            + "delivery_fee, total_amount, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, order.getCustomerId());
            statement.setLong(2, order.getRestaurantId());
            statement.setString(3, order.getStatus().name());
            statement.setString(4, order.getDeliveryAddress());
            statement.setBigDecimal(5, order.getSubtotal());
            statement.setBigDecimal(6, order.getDeliveryFee());
            statement.setBigDecimal(7, order.getTotalAmount());
            statement.setString(8, order.getNotes());
            return statement;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new IllegalStateException("The database did not return an order id.");
        }
        for (OrderItem item : order.getItems()) {
            jdbcTemplate.update(
                    "INSERT INTO order_items (order_id, menu_item_id, quantity, unit_price) VALUES (?, ?, ?, ?)",
                    generatedId.longValue(),
                    item.getMenuItemId(),
                    item.getQuantity(),
                    item.getUnitPrice());
        }
        return findByIdAndCustomerId(generatedId.longValue(), order.getCustomerId())
                .orElseThrow(() -> new IllegalStateException("The inserted order could not be reloaded."));
    }

    public List<FoodOrder> findAllByCustomerId(Long customerId) {
        List<FoodOrder> headers = jdbcTemplate.query(
                ORDER_SELECT + "WHERE o.customer_id = ? ORDER BY o.placed_at DESC, o.id DESC",
                this::mapOrder,
                customerId);
        return attachItems(headers);
    }

        public List<FoodOrder> findAll() {
                List<FoodOrder> headers = jdbcTemplate.query(
                                ORDER_SELECT + "ORDER BY o.placed_at DESC, o.id DESC",
                                this::mapOrder);
                return attachItems(headers);
        }

        public Optional<FoodOrder> findById(Long orderId) {
                List<FoodOrder> matches = jdbcTemplate.query(
                                ORDER_SELECT + "WHERE o.id = ?",
                                this::mapOrder,
                                orderId);
                return attachItems(matches).stream().findFirst();
        }

    public Optional<FoodOrder> findByIdAndCustomerId(Long orderId, Long customerId) {
        List<FoodOrder> matches = jdbcTemplate.query(
                ORDER_SELECT + "WHERE o.id = ? AND o.customer_id = ?",
                this::mapOrder,
                orderId,
                customerId);
        return attachItems(matches).stream().findFirst();
    }

    public boolean cancelPlacedOrder(Long orderId, Long customerId) {
        return jdbcTemplate.update(
                "UPDATE orders SET status = 'CANCELLED' "
                        + "WHERE id = ? AND customer_id = ? AND status = 'PLACED'",
                orderId,
                customerId) == 1;
    }

        public boolean cancelPlacedOrder(Long orderId) {
                return jdbcTemplate.update(
                                "UPDATE orders SET status = 'CANCELLED' WHERE id = ? AND status = 'PLACED'",
                                orderId) == 1;
        }

        public boolean advanceStatus(Long orderId, OrderStatus currentStatus, OrderStatus nextStatus) {
                return jdbcTemplate.update(
                                "UPDATE orders SET status = ? WHERE id = ? AND status = ?",
                                nextStatus.name(),
                                orderId,
                                currentStatus.name()) == 1;
        }

    private FoodOrder mapOrder(java.sql.ResultSet resultSet, int rowNumber) throws java.sql.SQLException {
        Timestamp placedAt = resultSet.getTimestamp("placed_at");
        return new FoodOrder(
                resultSet.getLong("id"),
                resultSet.getLong("customer_id"),
                resultSet.getLong("restaurant_id"),
                resultSet.getString("restaurant_name"),
                OrderStatus.valueOf(resultSet.getString("status")),
                resultSet.getString("delivery_address"),
                resultSet.getBigDecimal("subtotal"),
                resultSet.getBigDecimal("delivery_fee"),
                resultSet.getBigDecimal("total_amount"),
                resultSet.getString("notes"),
                placedAt.toLocalDateTime(),
                List.of());
    }

    private List<FoodOrder> attachItems(List<FoodOrder> orders) {
        List<FoodOrder> completeOrders = new ArrayList<>();
        for (FoodOrder order : orders) {
            completeOrders.add(new FoodOrder(
                    order.getId(),
                    order.getCustomerId(),
                    order.getRestaurantId(),
                    order.getRestaurantName(),
                    order.getStatus(),
                    order.getDeliveryAddress(),
                    order.getSubtotal(),
                    order.getDeliveryFee(),
                    order.getTotalAmount(),
                    order.getNotes(),
                    order.getPlacedAt(),
                    findItems(order.getId())));
        }
        return completeOrders;
    }

    private List<OrderItem> findItems(Long orderId) {
        return jdbcTemplate.query(
                "SELECT oi.id, oi.menu_item_id, mi.name, oi.quantity, oi.unit_price "
                        + "FROM order_items oi JOIN menu_items mi ON mi.id = oi.menu_item_id "
                        + "WHERE oi.order_id = ? ORDER BY oi.id",
                (resultSet, rowNumber) -> new OrderItem(
                        resultSet.getLong("id"),
                        resultSet.getLong("menu_item_id"),
                        resultSet.getString("name"),
                        resultSet.getInt("quantity"),
                        resultSet.getBigDecimal("unit_price")),
                orderId);
    }
}