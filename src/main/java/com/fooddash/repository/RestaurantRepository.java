package com.fooddash.repository;

import com.fooddash.model.Restaurant;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class RestaurantRepository {
    private final JdbcTemplate jdbcTemplate;

    public RestaurantRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Restaurant> findAll() {
        return findAll(null, false);
    }

    public List<Restaurant> findAll(String cuisine, boolean openNow) {
        StringBuilder sql = new StringBuilder(
                "SELECT id, name, cuisine, address, phone, minimum_order, delivery_fee, accepting_orders "
                        + "FROM restaurants WHERE 1 = 1 ");
        List<Object> parameters = new ArrayList<>();
        if (cuisine != null && !cuisine.isBlank()) {
            sql.append("AND LOWER(cuisine) = LOWER(?) ");
            parameters.add(cuisine.trim());
        }
        if (openNow) {
            sql.append("AND accepting_orders = TRUE ");
        }
        sql.append("ORDER BY name");

        return jdbcTemplate.query(sql.toString(),
                (resultSet, rowNumber) -> new Restaurant(
                        resultSet.getLong("id"),
                        resultSet.getString("name"),
                        resultSet.getString("cuisine"),
                        resultSet.getString("address"),
                        resultSet.getString("phone"),
                        resultSet.getBigDecimal("minimum_order"),
                        resultSet.getBigDecimal("delivery_fee"),
                        resultSet.getBoolean("accepting_orders")), parameters.toArray());
    }

    public Optional<Restaurant> findById(Long id) {
        List<Restaurant> matches = jdbcTemplate.query(
                "SELECT id, name, cuisine, address, phone, minimum_order, delivery_fee, accepting_orders "
                        + "FROM restaurants WHERE id = ?",
                (resultSet, rowNumber) -> new Restaurant(
                        resultSet.getLong("id"),
                        resultSet.getString("name"),
                        resultSet.getString("cuisine"),
                        resultSet.getString("address"),
                        resultSet.getString("phone"),
                        resultSet.getBigDecimal("minimum_order"),
                        resultSet.getBigDecimal("delivery_fee"),
                        resultSet.getBoolean("accepting_orders")), id);
        return matches.stream().findFirst();
    }

    public boolean existsByName(String name) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM restaurants WHERE name = ?", Integer.class, name);
        return count != null && count > 0;
    }

    public boolean existsByNameExceptId(String name, Long id) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM restaurants WHERE name = ? AND id <> ?",
                Integer.class,
                name,
                id);
        return count != null && count > 0;
    }

    public boolean update(Restaurant restaurant) {
        return jdbcTemplate.update(
                "UPDATE restaurants SET name = ?, cuisine = ?, address = ?, phone = ?, minimum_order = ?, "
                        + "delivery_fee = ?, accepting_orders = ? WHERE id = ?",
                restaurant.getName(),
                restaurant.getCuisine(),
                restaurant.getAddress(),
                restaurant.getPhone(),
                restaurant.getMinimumOrder(),
                restaurant.getDeliveryFee(),
                restaurant.isAcceptingOrders(),
                restaurant.getId()) == 1;
    }

    public boolean hasOrders(Long restaurantId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE restaurant_id = ?", Integer.class, restaurantId);
        return count != null && count > 0;
    }

    public boolean deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM restaurants WHERE id = ?", id) == 1;
    }

    public void deactivate(Long id) {
        jdbcTemplate.update("UPDATE restaurants SET accepting_orders = FALSE WHERE id = ?", id);
    }

    public Restaurant insert(Restaurant restaurant) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        PreparedStatementCreator statementCreator = connection -> {
            var statement = connection.prepareStatement(
                    "INSERT INTO restaurants (name, cuisine, address, phone, minimum_order, delivery_fee, accepting_orders) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, restaurant.getName());
            statement.setString(2, restaurant.getCuisine());
            statement.setString(3, restaurant.getAddress());
            statement.setString(4, restaurant.getPhone());
            statement.setBigDecimal(5, restaurant.getMinimumOrder());
            statement.setBigDecimal(6, restaurant.getDeliveryFee());
            statement.setBoolean(7, restaurant.isAcceptingOrders());
            return statement;
        };

        jdbcTemplate.update(statementCreator, keyHolder);
        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new IllegalStateException("The database did not return a restaurant id.");
        }
        return new Restaurant(
                generatedId.longValue(),
                restaurant.getName(),
                restaurant.getCuisine(),
                restaurant.getAddress(),
                restaurant.getPhone(),
                restaurant.getMinimumOrder(),
                restaurant.getDeliveryFee(),
                restaurant.isAcceptingOrders());
    }
}