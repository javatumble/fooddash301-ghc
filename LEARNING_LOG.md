# FoodDash Learning Log - P3: Vanilla + Spring REST 5.3

Study notes and architectural takeaways recorded per milestone.

## Milestone 1: Health Check, Layout & Read-Only Seed Data

### Files touched

- `src/main/java/com/fooddash/FoodDashWebInitializer.java` registers Spring MVC with the Servlet 3+ container used by external Tomcat 9.
- `src/main/java/com/fooddash/web/FoodDashWebConfig.java` configures MVC, H2, SQL startup scripts, `JdbcTemplate`, and Jackson's Java Time module.
- `src/main/java/com/fooddash/model/Restaurant.java`, `repository/RestaurantRepository.java`, and `service/RestaurantService.java` carry restaurant data from JDBC through the application layers.
- `src/main/java/com/fooddash/web/RestaurantController.java` and `HealthController.java` expose the read-only JSON endpoints `GET /api/restaurants` and `GET /api/health`.
- `src/main/webapp/index.html`, `app.js`, and `styles.css` provide the navigation and responsive restaurant list.
- Existing `src/main/resources/schema.sql` and `data.sql` already define and seed the database; Spring now runs them as the application context starts.

### Request and rendering flow

Tomcat creates the DispatcherServlet through `FoodDashWebInitializer`. Spring creates the H2 `DataSource`; `DataSourceInitializer` applies `schema.sql` and then `data.sql`. The browser's ES module requests relative `./api/health` and `./api/restaurants` URLs. The health controller checks the database with `SELECT 1`; the restaurant controller delegates through the service to the JDBC repository, which maps rows to `Restaurant` objects. Spring/Jackson serializes those objects as JSON. The browser builds the restaurant cards with DOM APIs and `textContent`, including cuisine, delivery fee, minimum order, and open/closed state.

This milestone has no write request binding or validation yet. Later form endpoints can bind JSON or form data to request DTOs, apply `javax.validation` constraints with `@Valid`, and return field errors as JSON. The current rendering path is a browser fetch followed by DOM updates, rather than server-side template rendering.

### Test locally on Windows

1. From the repository directory, run `mvn test-compile`.
2. Run `./run-local.ps1 -Action deploy` in PowerShell, then start the configured Tomcat 9 instance as printed by the script.
3. Open `http://localhost:8080/fooddash-rest5/`.
4. Confirm the seeded restaurant list and open/closed badges appear. Check `http://localhost:8080/fooddash-rest5/api/health` for `{"status":"UP","database":"UP"}` and `/fooddash-rest5/api/restaurants` for the restaurant JSON array.

## Milestone 2: Create & Validate a Restaurant

### Files touched

- `src/main/java/com/fooddash/web/dto/RestaurantRequest.java` binds the create payload and declares `javax.validation` constraints for required text, lengths, and non-negative monetary values.
- `src/main/java/com/fooddash/web/RestaurantController.java` accepts `POST /api/restaurants` with `@Valid @RequestBody` and returns `201 Created` with the inserted restaurant.
- `src/main/java/com/fooddash/web/ApiExceptionHandler.java` turns validation errors into a field-to-message map and duplicate names into a `409 Conflict` name error.
- `src/main/java/com/fooddash/service/RestaurantService.java` checks for an existing name, creates the domain object, and protects the insert against a database uniqueness race.
- `src/main/java/com/fooddash/repository/RestaurantRepository.java` checks names and inserts with a prepared statement, returning the generated id.
- `src/main/webapp/index.html`, `app.js`, and `styles.css` add a responsive restaurant form dialog, submit JSON, show field-level errors, and refresh the list on success.

### Request binding, validation, and rendering

The form reads the six fields and sends JSON to the context-relative `./api/restaurants` endpoint. Spring/Jackson binds the request body to `RestaurantRequest`; `@Valid` runs its `javax.validation` constraints before the controller calls the service. `ApiExceptionHandler` returns validation failures as `400` and duplicate names as `409`, both with a `fieldErrors` object. The page places each message next to its input, marks the field invalid for assistive technology, and keeps the dialog open. On `201`, the dialog closes and the browser performs a fresh `GET ./api/restaurants` to render the updated list.

### Test locally on Windows

1. Run `mvn test-compile` from the repository directory.
2. In PowerShell, run `./run-local.ps1 -Action deploy`, then start the configured Tomcat 9 instance as printed by the script.
3. Open `http://localhost:8080/fooddash-rest5/`, choose **New Restaurant**, and submit valid values; confirm the new restaurant appears in the list.
4. Submit blank required fields, a negative fee, and an existing restaurant name. Confirm required fields and amounts show inline errors, and the duplicate name is attached to the name field.

## Milestone 3: Menu Browsing & Filtering

### Files touched

- `src/main/java/com/fooddash/model/MenuCategory.java` and `MenuItem.java` represent the menu category enum and read-only menu response data.
- `src/main/java/com/fooddash/repository/MenuItemRepository.java` queries menu rows by restaurant and optional category; `MenuItemService.java` carries that query through the service layer.
- `src/main/java/com/fooddash/web/MenuItemController.java` exposes `GET /api/restaurants/{restaurantId}/menu-items?category=...`.
- `RestaurantRepository.java`, `RestaurantService.java`, and `RestaurantController.java` add cuisine and open-now filters to `GET /api/restaurants`.
- `src/main/webapp/index.html`, `app.js`, and `styles.css` add restaurant filters, hash-based restaurant detail navigation, category-grouped menu results, and unavailable item styling.

### Query binding and rendering

Restaurant filters are form controls in the browser. The ES module serializes selected cuisine and open-now state into query parameters; Spring binds those values with `@RequestParam`, then the repository builds a parameterized SQL query. Selecting a restaurant adds a hash route and fetches its menu from the nested restaurant endpoint. Spring binds the optional category to `MenuCategory`; the repository filters by restaurant id and category, then orders items by category and name. The browser groups returned items by category and renders names, descriptions, prices, and add-to-cart controls. Unavailable items receive a muted style and a disabled button. The current milestone displays add-to-cart controls; cart behavior is introduced in Milestone 4.

### Test locally on Windows

1. Run `mvn test-compile` from the repository directory.
2. Deploy with `./run-local.ps1 -Action deploy` in PowerShell, start the configured Tomcat 9 instance, and open `http://localhost:8080/fooddash-rest5/`.
3. Filter by `Italian` and enable **Open now**; verify the restaurant endpoint accepts `?cuisine=Italian&openNow=true` and only matching open restaurants remain.
4. Open Bella Napoli, filter its menu by **Dessert**, and confirm Tiramisu is greyed out with its add-to-cart button disabled. Switch to **All categories** to see the menu grouped into categories.

## Milestone 4: Cart, Checkout & Order Tracking

### Files touched

- `src/main/java/com/fooddash/model/OrderStatus.java`, `FoodOrder.java`, and `OrderItem.java` represent order state and response data.
- `src/main/java/com/fooddash/web/dto/CreateOrderRequest.java` and `CreateOrderItemRequest.java` bind and validate checkout data, including nested item quantity constraints.
- `src/main/java/com/fooddash/repository/OrderRepository.java` persists the order and item rows, loads customer orders with item details, and conditionally cancels placed orders. Restaurant and menu repositories now support the authoritative checkout lookups.
- `src/main/java/com/fooddash/service/OrderService.java` enforces restaurant, item, availability, quantity, subtotal, and ownership rules; `@Transactional` keeps order and line inserts atomic.
- `src/main/java/com/fooddash/web/OrderController.java`, `ApiExceptionHandler.java`, and `FoodDashWebConfig.java` expose the order endpoints, JSON rule errors, and transaction manager.
- `src/main/webapp/index.html`, `app.js`, and `styles.css` add a session cart, quantity controls, checkout form, My Orders list, status tracker, and placed-order cancellation.

### Request binding, validation, and rendering

The browser keeps one restaurant's cart in `sessionStorage`, displays a cent-based running subtotal, and sends `POST /api/orders` with customer, restaurant, address, notes, menu ids, and quantities. Spring/Jackson binds the body to `CreateOrderRequest`; `@Valid` cascades into each `CreateOrderItemRequest` and enforces address, non-empty items, and quantity 1-20. The transactional service reloads the restaurant and each menu item, rejects closed restaurants, unavailable or cross-restaurant items, duplicate lines, and subtotals below the restaurant minimum, then computes totals from current database prices and the restaurant delivery fee. The repository inserts the order and price-snapshot lines in the same transaction. The browser requests `GET /api/orders?customerId=1` for the seeded demo customer, renders each status stage, and sends `POST /api/orders/{id}/cancel?customerId=1`; the service only changes orders still in `PLACED` state.

### Test locally on Windows

1. Run `mvn test-compile` from the repository directory.
2. Deploy with `./run-local.ps1 -Action deploy` in PowerShell, start the configured Tomcat 9 instance, and open `http://localhost:8080/fooddash-rest5/`.
3. Open Bella Napoli, add Bruschetta and Margherita Pizza, adjust quantities, and verify the subtotal updates. Try adding an item from another restaurant and confirm the cart must be replaced.
4. Attempt checkout below Bella Napoli's `$15.00` minimum, then meet the minimum and place the order. Confirm the new order appears under **My Orders** with status `PLACED`, price/fee totals, and an enabled cancel action.
5. Add the unavailable Tiramisu or select closed Burger Barn and confirm checkout is blocked. Confirm the seeded `PREPARING` and `DELIVERED` orders do not offer cancellation.

## Milestone 5: Management CRUD & Session Authentication

### Files touched

- `src/main/java/com/fooddash/model/UserRole.java` and `AuthenticatedUser.java` represent the authenticated demo principal and its role.
- `src/main/java/com/fooddash/service/DemoAuthenticationService.java`, `InvalidCredentialsException.java`, `web/AuthenticationController.java`, `web/AuthSessionAttributes.java`, and `web/ApiSecurityInterceptor.java` implement demo login/logout, session identity, role authorization, and CSRF-token checks for mutations.
- `src/main/java/com/fooddash/web/dto/LoginRequest.java`, `MenuItemRequest.java`, and `UpdateOrderStatusRequest.java` bind and validate authentication, menu management, and status requests. `RestaurantRequest.java` also supports toggling accepting-orders state.
- `RestaurantRepository.java` and `RestaurantService.java` add edit/delete behavior, closing restaurants with historical orders. `MenuItemRepository.java` and `MenuItemService.java` add create/edit/delete behavior, marking historically ordered items unavailable instead of deleting them.
- `RestaurantController.java` and `MenuItemController.java` expose the protected management endpoints. `OrderRepository.java`, `OrderService.java`, and `OrderController.java` bind order ownership to the session, support admin/staff views, and allow only sequential status advancement.
- `FoodDashWebConfig.java` registers the API interceptor. `ApiExceptionHandler.java` returns invalid-login and order-rule failures in the existing JSON error shape.
- `src/main/webapp/index.html`, `app.js`, and `styles.css` add sign-in/out, role-specific management controls, edit dialogs, status advancement, and authenticated order actions.

### Request binding, authorization, and rendering

The sign-in form sends JSON to `POST /api/auth/login`. The authentication service checks the three in-memory demo accounts, rotates/creates the servlet session, and stores the principal and a CSRF token. The frontend fetches `GET /api/auth/session` on page load to render the account and role-specific controls. `ApiSecurityInterceptor` permits public browse GETs, requires a session for order access and writes, checks the role for each mutation path, and requires `X-CSRF-Token` on authenticated state-changing requests.

Restaurant and menu forms bind JSON to validated request DTOs. Admins can manage restaurants; admins and restaurant staff can manage menu items. A delete checks the relevant order references: if history exists, the restaurant is closed or the item is marked unavailable instead of deleting a referenced row. Checkout no longer trusts a customer id from the browser; it comes from the authenticated session. Staff/admin status updates bind an `OrderStatus` and the service accepts only the next step (`PLACED` to `PREPARING` to `OUT_FOR_DELIVERY` to `DELIVERED`). The browser renders controls by role, prompts before deletes, refreshes the affected lists, and only shows customer cancellation for `PLACED` orders. The demo credentials are intentionally simple and stored in memory; this is a learning setup, not production authentication.

### Test locally on Windows

1. Run `mvn test-compile` from the repository directory.
2. Deploy with `./run-local.ps1 -Action deploy` in PowerShell, start the configured Tomcat 9 instance, and open `http://localhost:8080/fooddash-rest5/`.
3. Sign in as `admin` / `admin123`; edit a restaurant and menu item, then delete Thai Orchid and Pad Thai. Because both appear in past orders, confirm the restaurant is closed and Pad Thai becomes unavailable instead of either row being removed. Try a restaurant/item without order history to confirm physical deletion.
4. Sign in as `staff` / `staff123`; create/edit/delete a menu item and advance an order one status step at a time. Confirm restaurant controls and customer checkout are unavailable, and a skipped or reversed status is rejected.
5. Sign in as `sam` / `sam123`; place an eligible order, view only Sam's orders, and cancel a `PLACED` order. Confirm menu/restaurant management and staff status actions are rejected.
6. Sign out and confirm protected writes fail without a session. Requests made with a session but without the CSRF header should also be rejected.
