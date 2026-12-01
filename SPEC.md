# FoodDash - Cross-Stack Full-Stack Learning Specification

## 1. Purpose
Build the same **Restaurant Delivery Website ("FoodDash")** across several distinct architectures.
Goal: compare server-side MVC, decoupled REST + Vanilla JS, and modern SPA + Spring Boot patterns using one identical domain.

## 2. Domain Data Model
### Entity 1: `Restaurant` (table `restaurants`)
- `id`: Long (PK, auto-increment)
- `name`: String (Required; unique; 2-80 characters)
- `cuisine`: String (Required; 3-40 characters; e.g. Italian, Thai, Burgers)
- `address`: String (Required; max 150 characters)
- `phone`: String (Optional; max 20 characters)
- `minimumOrder`: Decimal (Required; min value 0; default `0`; order subtotal must reach this amount)
- `deliveryFee`: Decimal (Required; min value 0; default `0`)
- `acceptingOrders`: Boolean (Optional; default `True`; false = restaurant is closed for new orders)

### Entity 2: `MenuItem` (table `menu_items`)
- `id`: Long (PK, auto-increment)
- `restaurantId`: Long (Required; FK -> `Restaurant.id`)
- `name`: String (Required; 2-80 characters)
- `description`: String (Optional; max 250 characters)
- `category`: Enum (Required; one of `STARTER`, `MAIN`, `DESSERT`, `DRINK`; default `MAIN`)
- `price`: Decimal (Required; min value 0.01; must be greater than 0)
- `available`: Boolean (Optional; default `True`; unavailable items cannot be ordered)

### Entity 3: `Customer` (table `customers`)
- `id`: Long (PK, auto-increment)
- `fullName`: String (Required; 3-100 characters)
- `email`: String (Required; unique; max 120 characters; pattern `^[^@\s]+@[^@\s]+$`)
- `phone`: String (Optional; max 20 characters)
- `defaultAddress`: String (Optional; max 200 characters)

### Entity 4: `FoodOrder` (table `orders`)
- `id`: Long (PK, auto-increment)
- `customerId`: Long (Required; FK -> `Customer.id`)
- `restaurantId`: Long (Required; FK -> `Restaurant.id`)
- `status`: Enum (Required; one of `PLACED`, `PREPARING`, `OUT_FOR_DELIVERY`, `DELIVERED`, `CANCELLED`; default `PLACED`)
- `deliveryAddress`: String (Required; 5-200 characters)
- `subtotal`: Decimal (Required; min value 0; default `0`; sum of item quantity x unit price)
- `deliveryFee`: Decimal (Required; min value 0; default `0`; copied from the restaurant when the order is placed)
- `totalAmount`: Decimal (Required; min value 0; default `0`; subtotal + deliveryFee)
- `notes`: String (Optional; max 250 characters)
- `placedAt`: DateTime (auto-set when the order is placed)

### Entity 5: `OrderItem` (table `order_items`)
- `id`: Long (PK, auto-increment)
- `orderId`: Long (Required; FK -> `FoodOrder.id`)
- `menuItemId`: Long (Required; FK -> `MenuItem.id`)
- `quantity`: Integer (Required; value 1..20)
- `unitPrice`: Decimal (Required; min value 0.01; price snapshot taken when ordered, later menu price changes must not alter old orders)

## 3. Incremental Build Milestones
### Milestone 1: Health Check, Layout & Read-Only Seed Data
- Load `schema.sql` and `data.sql` on startup into the database.
- Render a navigation bar (`Restaurants` | `My Orders`) and a restaurant list showing cuisine, delivery fee, minimum order and an Open/Closed badge.

### Milestone 2: Create & Validate a Restaurant (Form Handling)
- Add a "New Restaurant" form (`name`, `cuisine`, `address`, `phone`, `minimumOrder`, `deliveryFee`).
- Reject a duplicate `name`, blank required fields or negative amounts with field-level error messages.
- Redirect or refresh the list upon success (Post-Redirect-Get).

### Milestone 3: Menu Browsing & Filtering (Master-Detail + Query Params)
- Clicking a Restaurant opens its menu, grouped by category.
- Filter restaurants by `cuisine` and "open now"; filter menu items by `category`.
- Show unavailable items greyed out with the add-to-cart button disabled.

### Milestone 4: Cart, Checkout & Order Tracking
- Add items to a cart (quantity 1-20, items from one restaurant only) and show a running subtotal.
- Block checkout when the restaurant is closed, an item is unavailable, or the subtotal is below `minimumOrder`.
- Place the order: copy `unitPrice` and `deliveryFee`, compute `totalAmount`, and save the order with its items in one transaction.
- Show "My Orders" with a status tracker, and let a customer cancel while the order is still `PLACED`.

### Milestone 5: Management CRUD & Simple Session / Token Authentication
- Edit and delete menu items and restaurants (with a confirmation prompt); a restaurant or menu item that appears in past orders cannot be deleted - deactivate it instead.
- Restaurant staff advance order status: `PLACED` -> `PREPARING` -> `OUT_FOR_DELIVERY` -> `DELIVERED` (no skipping, no going back).
- Use the demo users in the Demo Authentication section to restrict who can do what.

## 4. Demo Authentication
| Username | Password | Role | Permissions |
| :--- | :--- | :--- | :--- |
| `admin` | `admin123` | ADMIN | manage restaurants, menus, customers and all orders |
| `staff` | `staff123` | RESTAURANT_STAFF | manage menu items and advance order status |
| `sam` | `sam123` | CUSTOMER | browse menus, place orders, view and cancel own orders |
