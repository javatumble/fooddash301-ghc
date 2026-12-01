package com.fooddash.repository;

import com.fooddash.model.MenuCategory;
import com.fooddash.model.MenuItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class MenuItemRepository {
    private static final String SELECT_COLUMNS =
            "SELECT id, restaurant_id, name, description, category, price, available FROM menu_items ";

    private final JdbcTemplate jdbcTemplate;

    public MenuItemRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<MenuItem> findByRestaurantId(Long restaurantId, MenuCategory category) {
        StringBuilder sql = new StringBuilder(SELECT_COLUMNS).append("WHERE restaurant_id = ? ");
        List<Object> parameters = new ArrayList<>();
        parameters.add(restaurantId);
        if (category != null) {
            sql.append("AND category = ? ");
            parameters.add(category.name());
        }
        sql.append("ORDER BY CASE category "
                + "WHEN 'STARTER' THEN 1 WHEN 'MAIN' THEN 2 WHEN 'DESSERT' THEN 3 "
                + "WHEN 'DRINK' THEN 4 ELSE 5 END, name");

        return jdbcTemplate.query(sql.toString(), (resultSet, rowNumber) -> new MenuItem(
                resultSet.getLong("id"),
                resultSet.getLong("restaurant_id"),
                resultSet.getString("name"),
                resultSet.getString("description"),
                MenuCategory.valueOf(resultSet.getString("category")),
                resultSet.getBigDecimal("price"),
                resultSet.getBoolean("available")), parameters.toArray());
    }

    public Optional<MenuItem> findByIdAndRestaurantId(Long menuItemId, Long restaurantId) {
        List<MenuItem> matches = jdbcTemplate.query(
                SELECT_COLUMNS + "WHERE id = ? AND restaurant_id = ?",
                (resultSet, rowNumber) -> new MenuItem(
                        resultSet.getLong("id"),
                        resultSet.getLong("restaurant_id"),
                        resultSet.getString("name"),
                        resultSet.getString("description"),
                        MenuCategory.valueOf(resultSet.getString("category")),
                        resultSet.getBigDecimal("price"),
                        resultSet.getBoolean("available")),
                menuItemId,
                restaurantId);
        return matches.stream().findFirst();
    }

    public MenuItem insert(MenuItem item) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            var statement = connection.prepareStatement(
                    "INSERT INTO menu_items (restaurant_id, name, description, category, price, available) "
                            + "VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, item.getRestaurantId());
            statement.setString(2, item.getName());
            statement.setString(3, item.getDescription());
            statement.setString(4, item.getCategory().name());
            statement.setBigDecimal(5, item.getPrice());
            statement.setBoolean(6, item.isAvailable());
            return statement;
        }, keyHolder);
        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new IllegalStateException("The database did not return a menu item id.");
        }
        return new MenuItem(
                generatedId.longValue(),
                item.getRestaurantId(),
                item.getName(),
                item.getDescription(),
                item.getCategory(),
                item.getPrice(),
                item.isAvailable());
    }

    public boolean update(MenuItem item) {
        return jdbcTemplate.update(
                "UPDATE menu_items SET name = ?, description = ?, category = ?, price = ?, available = ? "
                        + "WHERE id = ? AND restaurant_id = ?",
                item.getName(),
                item.getDescription(),
                item.getCategory().name(),
                item.getPrice(),
                item.isAvailable(),
                item.getId(),
                item.getRestaurantId()) == 1;
    }

    public boolean hasOrders(Long menuItemId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM order_items WHERE menu_item_id = ?", Integer.class, menuItemId);
        return count != null && count > 0;
    }

    public boolean deleteById(Long menuItemId, Long restaurantId) {
        return jdbcTemplate.update(
                "DELETE FROM menu_items WHERE id = ? AND restaurant_id = ?",
                menuItemId,
                restaurantId) == 1;
    }

    public void deactivate(Long menuItemId, Long restaurantId) {
        jdbcTemplate.update(
                "UPDATE menu_items SET available = FALSE WHERE id = ? AND restaurant_id = ?",
                menuItemId,
                restaurantId);
    }
}