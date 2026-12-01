MERGE INTO restaurants (id, name, cuisine, address, phone, minimum_order, delivery_fee, accepting_orders) KEY(id) VALUES
(1, 'Bella Napoli', 'Italian', '12 Market Street', '555-0101', 15, 3.5, TRUE),
(2, 'Thai Orchid', 'Thai', '48 River Road', '555-0102', 20, 4, TRUE),
(3, 'Burger Barn', 'Burgers', '7 Elm Avenue', '555-0103', 10, 2.5, FALSE);

ALTER TABLE restaurants ALTER COLUMN id RESTART WITH 4;

MERGE INTO menu_items (id, restaurant_id, name, description, category, price, available) KEY(id) VALUES
(1, 1, 'Bruschetta', 'Grilled bread, tomato, basil', 'STARTER', 6.5, TRUE),
(2, 1, 'Margherita Pizza', 'Tomato, mozzarella, basil', 'MAIN', 12, TRUE),
(3, 1, 'Tiramisu', 'Classic coffee dessert', 'DESSERT', 5.75, FALSE),
(4, 2, 'Pad Thai', 'Rice noodles, tamarind, peanuts', 'MAIN', 13.5, TRUE),
(5, 2, 'Green Curry', 'Coconut milk, basil, chilli', 'MAIN', 14.25, TRUE),
(6, 2, 'Thai Iced Tea', 'Sweet milk tea over ice', 'DRINK', 3.75, TRUE),
(7, 3, 'Classic Cheeseburger', 'Beef patty, cheddar, pickles', 'MAIN', 9.25, TRUE);

ALTER TABLE menu_items ALTER COLUMN id RESTART WITH 8;

MERGE INTO customers (id, full_name, email, phone, default_address) KEY(id) VALUES
(1, 'Sam Rivera', 'sam@fooddash.example', '555-0201', '221 Oak Lane, Apt 4'),
(2, 'Priya O''Neil', 'priya@fooddash.example', '555-0202', '90 Harbor Drive');

ALTER TABLE customers ALTER COLUMN id RESTART WITH 3;

MERGE INTO orders (id, customer_id, restaurant_id, status, delivery_address, subtotal, delivery_fee, total_amount, notes, placed_at) KEY(id) VALUES
(1, 1, 1, 'DELIVERED', '221 Oak Lane, Apt 4', 25, 3.5, 28.5, 'Ring the bell twice', DATEADD('DAY', -3, CURRENT_TIMESTAMP)),
(2, 2, 2, 'PREPARING', '90 Harbor Drive', 31.5, 4, 35.5, NULL, CURRENT_TIMESTAMP);

ALTER TABLE orders ALTER COLUMN id RESTART WITH 3;

MERGE INTO order_items (id, order_id, menu_item_id, quantity, unit_price) KEY(id) VALUES
(1, 1, 1, 2, 6.5),
(2, 1, 2, 1, 12),
(3, 2, 4, 1, 13.5),
(4, 2, 5, 1, 14.25),
(5, 2, 6, 1, 3.75);

ALTER TABLE order_items ALTER COLUMN id RESTART WITH 6;
