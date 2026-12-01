const restaurantList = document.querySelector("#restaurant-list");
const resultCount = document.querySelector("#result-count");
const serviceState = document.querySelector("#service-state");
const restaurantDialog = document.querySelector("#new-restaurant-dialog");
const restaurantForm = document.querySelector("#restaurant-form");
const formStatus = document.querySelector("#form-status");
const pageAnnouncement = document.querySelector("#page-announcement");
const restaurantFilters = document.querySelector("#restaurant-filters");
const cuisineFilter = document.querySelector("#cuisine-filter");
const openNowFilter = document.querySelector("#open-now-filter");
const menuView = document.querySelector("#menu-view");
const menuTitle = document.querySelector("#menu-title");
const menuSubtitle = document.querySelector("#menu-subtitle");
const categoryFilter = document.querySelector("#category-filter");
const menuGroups = document.querySelector("#menu-groups");
const cartView = document.querySelector("#cart-view");
const cartCount = document.querySelector("#cart-count");
const cartRestaurant = document.querySelector("#cart-restaurant");
const cartEmpty = document.querySelector("#cart-empty");
const cartContent = document.querySelector("#cart-content");
const cartItems = document.querySelector("#cart-items");
const cartSubtotal = document.querySelector("#cart-subtotal");
const cartDeliveryFee = document.querySelector("#cart-delivery-fee");
const cartTotal = document.querySelector("#cart-total");
const cartRule = document.querySelector("#cart-rule");
const checkoutForm = document.querySelector("#checkout-form");
const checkoutStatus = document.querySelector("#checkout-status");
const placeOrderButton = document.querySelector("#place-order");
const ordersView = document.querySelector("#orders-view");
const ordersList = document.querySelector("#orders-list");
const ordersStatus = document.querySelector("#orders-status");
const restaurantsSection = document.querySelector(".restaurant-section");
const accountLabel = document.querySelector("#account-label");
const loginTrigger = document.querySelector("#login-trigger");
const logoutTrigger = document.querySelector("#logout-trigger");
const loginDialog = document.querySelector("#login-dialog");
const loginForm = document.querySelector("#login-form");
const loginStatus = document.querySelector("#login-status");
const menuItemDialog = document.querySelector("#menu-item-dialog");
const menuItemForm = document.querySelector("#menu-item-form");
const menuItemStatus = document.querySelector("#menu-item-status");

function readCart() {
  try {
    const savedCart = JSON.parse(sessionStorage.getItem("fooddash-cart"));
    if (savedCart && Array.isArray(savedCart.items)) return savedCart;
  } catch (error) {
    console.warn("Saved cart could not be restored.", error);
  }
  return {
    restaurantId: null,
    restaurantName: "",
    minimumOrder: 0,
    deliveryFee: 0,
    acceptingOrders: true,
    items: [],
  };
}

let allRestaurants = null;
let selectedRestaurant = null;
let menuRequestVersion = 0;
let cartRequestVersion = 0;
let ordersRequestVersion = 0;
let cart = readCart();
let currentUser = null;
let csrfToken = null;
let editingRestaurantId = null;
let editingMenuItemId = null;

function csrfHeaders(headers = {}) {
  return csrfToken ? { ...headers, "X-CSRF-Token": csrfToken } : headers;
}

function isAdministrator() {
  return currentUser?.role === "ADMIN";
}

function canManageMenu() {
  return isAdministrator() || currentUser?.role === "RESTAURANT_STAFF";
}

async function loadCurrentSession() {
  const response = await fetch("./api/auth/session");
  if (!response.ok) throw new Error("Account session could not be loaded.");
  const session = await response.json();
  currentUser = session.authenticated ? session : null;
  csrfToken = currentUser ? session.csrfToken : null;
  updateAuthControls();
}

function updateAuthControls() {
  const signedIn = currentUser !== null;
  accountLabel.textContent = signedIn
    ? `${currentUser.displayName} · ${currentUser.role.replaceAll("_", " ")}`
    : "Guest";
  loginTrigger.hidden = signedIn;
  logoutTrigger.hidden = !signedIn;
  document.querySelector("#open-restaurant-form").hidden = !isAdministrator();
  document.querySelector("#new-menu-item").hidden =
    !canManageMenu() || !selectedRestaurant;
}

function makeElement(tagName, className, text) {
  const element = document.createElement(tagName);
  if (className) element.className = className;
  if (text !== undefined) element.textContent = text;
  return element;
}

function makeMetric(label, value) {
  const metric = makeElement("div", "metric");
  metric.append(makeElement("span", "metric-label", label));
  metric.append(makeElement("span", "metric-value", value));
  return metric;
}

function renderRestaurant(restaurant, index) {
  const card = makeElement("article", "restaurant-card");
  card.style.setProperty("--card-order", index);

  const topLine = makeElement("div", "card-topline");
  const cuisine = makeElement("span", "cuisine-tag", restaurant.cuisine);
  const status = makeElement(
    "span",
    `open-status ${restaurant.acceptingOrders ? "is-open" : "is-closed"}`,
    restaurant.acceptingOrders ? "Open" : "Closed",
  );
  topLine.append(cuisine, status);

  const name = makeElement("h3", "restaurant-name", restaurant.name);
  const address = makeElement("p", "restaurant-address", restaurant.address);
  const metrics = makeElement("div", "metrics");
  metrics.append(
    makeMetric("Delivery", `$${Number(restaurant.deliveryFee).toFixed(2)}`),
    makeMetric("Minimum", `$${Number(restaurant.minimumOrder).toFixed(2)}`),
  );
  const menuButton = makeElement("button", "menu-link", "View menu");
  menuButton.type = "button";
  menuButton.dataset.restaurantId = restaurant.id;
  menuButton.setAttribute("aria-label", `View ${restaurant.name} menu`);

  card.append(topLine, name, address, metrics, menuButton);
  if (isAdministrator()) {
    const management = makeElement("div", "management-actions");
    const edit = makeElement("button", "management-button", "Edit");
    edit.type = "button";
    edit.addEventListener("click", () => openRestaurantEditor(restaurant));
    const remove = makeElement(
      "button",
      "management-button is-destructive",
      "Delete",
    );
    remove.type = "button";
    remove.addEventListener("click", () => deleteRestaurant(restaurant));
    management.append(edit, remove);
    card.append(management);
  }
  return card;
}

function renderRestaurants(restaurants) {
  restaurantList.replaceChildren();
  resultCount.textContent = `${restaurants.length} ${restaurants.length === 1 ? "place" : "places"}`;

  if (restaurants.length === 0) {
    restaurantList.append(
      makeElement("p", "empty-message", "No restaurants are listed yet."),
    );
    return;
  }

  restaurants.forEach((restaurant, index) => {
    restaurantList.append(renderRestaurant(restaurant, index));
  });
}

function populateCuisineFilter(restaurants) {
  const currentCuisine = cuisineFilter.value;
  cuisineFilter.replaceChildren(makeElement("option", "", "All cuisines"));
  cuisineFilter.firstElementChild.value = "";

  [...new Set(restaurants.map((restaurant) => restaurant.cuisine))]
    .sort((left, right) => left.localeCompare(right))
    .forEach((cuisine) => {
      const option = makeElement("option", "", cuisine);
      option.value = cuisine;
      cuisineFilter.append(option);
    });

  cuisineFilter.value = [...cuisineFilter.options].some(
    (option) => option.value === currentCuisine,
  )
    ? currentCuisine
    : "";
}

async function loadRestaurants(refresh = false) {
  if (refresh || allRestaurants === null) {
    const response = await fetch("./api/restaurants");
    if (!response.ok) throw new Error("Restaurants could not be loaded.");
    allRestaurants = await response.json();
    populateCuisineFilter(allRestaurants);
    const cartOwner = allRestaurants.find(
      (restaurant) => restaurant.id === cart.restaurantId,
    );
    if (cartOwner) {
      cart.restaurantName = cartOwner.name;
      cart.minimumOrder = Number(cartOwner.minimumOrder);
      cart.deliveryFee = Number(cartOwner.deliveryFee);
      cart.acceptingOrders = cartOwner.acceptingOrders;
      saveCart();
      updateCartCount();
    }
  }

  const query = new URLSearchParams();
  if (cuisineFilter.value) query.set("cuisine", cuisineFilter.value);
  if (openNowFilter.checked) query.set("openNow", "true");

  let visibleRestaurants = allRestaurants;
  if (query.size > 0) {
    const response = await fetch(`./api/restaurants?${query.toString()}`);
    if (!response.ok)
      throw new Error("Restaurant filters could not be applied.");
    visibleRestaurants = await response.json();
  }
  renderRestaurants(visibleRestaurants);
}

async function loadPageData(refreshRestaurants = false) {
  try {
    await loadCurrentSession();
    const healthResponse = await fetch("./api/health");
    if (!healthResponse.ok) throw new Error("FoodDash health check failed.");
    const health = await healthResponse.json();
    serviceState.classList.add("is-healthy");
    serviceState.lastElementChild.textContent =
      health.database === "UP" ? "All systems ready" : "Service issue";
    await loadRestaurants(refreshRestaurants);
    renderCurrentView();
  } catch (error) {
    serviceState.classList.add("is-unhealthy");
    serviceState.lastElementChild.textContent = "Service unavailable";
    resultCount.textContent = "Unavailable";
    restaurantList.replaceChildren(
      makeElement(
        "p",
        "error-message",
        "Restaurants could not be loaded. Check that the FoodDash server is running and try again.",
      ),
    );
    console.error(error);
  }
}

function renderMenuItems(items) {
  menuGroups.replaceChildren();
  if (items.length === 0) {
    menuGroups.append(
      makeElement("p", "empty-message", "No menu items match this category."),
    );
    return;
  }

  const categoryOrder = ["STARTER", "MAIN", "DESSERT", "DRINK"];
  categoryOrder.forEach((category) => {
    const categoryItems = items.filter((item) => item.category === category);
    if (categoryItems.length === 0) return;

    const group = makeElement("section", "menu-category");
    const heading = makeElement(
      "h3",
      "menu-category-title",
      `${category[0]}${category.slice(1).toLowerCase()}`,
    );
    const itemList = makeElement("div", "menu-item-list");
    categoryItems.forEach((item) => {
      const itemCard = makeElement(
        "article",
        `menu-item${item.available ? "" : " is-unavailable"}`,
      );
      const details = makeElement("div", "menu-item-details");
      details.append(makeElement("h4", "menu-item-name", item.name));
      if (item.description) {
        details.append(
          makeElement("p", "menu-item-description", item.description),
        );
      }

      const action = makeElement("div", "menu-item-action");
      action.append(
        makeElement(
          "span",
          "menu-item-price",
          `$${Number(item.price).toFixed(2)}`,
        ),
      );
      const addButton = makeElement(
        "button",
        "add-to-cart-button",
        "Add to cart",
      );
      addButton.type = "button";
      addButton.disabled = !item.available;
      if (!item.available)
        addButton.setAttribute("aria-label", `${item.name} unavailable`);
      addButton.addEventListener("click", () =>
        addToCart(item, selectedRestaurant),
      );
      action.append(addButton);
      itemCard.append(details, action);
      if (canManageMenu()) {
        const management = makeElement(
          "div",
          "management-actions menu-management-actions",
        );
        const edit = makeElement("button", "management-button", "Edit");
        edit.type = "button";
        edit.addEventListener("click", () => openMenuItemEditor(item));
        const remove = makeElement(
          "button",
          "management-button is-destructive",
          "Delete",
        );
        remove.type = "button";
        remove.addEventListener("click", () => deleteMenuItem(item));
        management.append(edit, remove);
        itemCard.append(management);
      }
      itemList.append(itemCard);
    });

    group.append(heading, itemList);
    menuGroups.append(group);
  });
}

async function loadMenuItems() {
  if (!selectedRestaurant) return;
  const restaurantId = selectedRestaurant.id;
  const requestVersion = ++menuRequestVersion;
  const query = new URLSearchParams();
  if (categoryFilter.value) query.set("category", categoryFilter.value);
  const queryString = query.size > 0 ? `?${query.toString()}` : "";
  menuGroups.replaceChildren(
    makeElement("p", "loading-message", "Loading menu..."),
  );

  try {
    const response = await fetch(
      `./api/restaurants/${encodeURIComponent(restaurantId)}/menu-items${queryString}`,
    );
    if (!response.ok) throw new Error("This menu could not be loaded.");
    const items = await response.json();
    if (requestVersion === menuRequestVersion) renderMenuItems(items);
  } catch (error) {
    if (requestVersion === menuRequestVersion) {
      menuGroups.replaceChildren(
        makeElement(
          "p",
          "error-message",
          "This menu could not be loaded. Try again.",
        ),
      );
    }
    console.error(error);
  }
}

function renderCurrentView() {
  updateAuthControls();
  restaurantsSection.hidden = true;
  menuView.hidden = true;
  cartView.hidden = true;
  ordersView.hidden = true;

  if (location.hash === "#cart") {
    cartView.hidden = false;
    setActiveNavigation("cart-nav");
    loadCartView();
    return;
  }
  if (location.hash === "#my-orders") {
    ordersView.hidden = false;
    setActiveNavigation("orders-nav");
    loadOrders();
    return;
  }

  const match = location.hash.match(/^#restaurant-(\d+)$/);
  if (!match) {
    menuRequestVersion += 1;
    selectedRestaurant = null;
    restaurantsSection.hidden = false;
    updateAuthControls();
    setActiveNavigation("restaurants-nav");
    return;
  }

  const restaurantId = Number(match[1]);
  selectedRestaurant = allRestaurants?.find(
    (restaurant) => restaurant.id === restaurantId,
  );
  menuView.hidden = false;
  updateAuthControls();
  setActiveNavigation("restaurants-nav");

  if (!selectedRestaurant) {
    menuTitle.textContent = "Restaurant unavailable";
    menuSubtitle.textContent = "This restaurant is not in the current list.";
    menuGroups.replaceChildren();
    return;
  }

  menuTitle.textContent = selectedRestaurant.name;
  menuSubtitle.textContent = `${selectedRestaurant.cuisine} · ${selectedRestaurant.address}`;
  categoryFilter.value = "";
  loadMenuItems();
}

function setActiveNavigation(activeId) {
  document.querySelectorAll(".topbar nav .nav-link").forEach((link) => {
    link.classList.toggle("is-active", link.id === activeId);
  });
}

function saveCart() {
  sessionStorage.setItem("fooddash-cart", JSON.stringify(cart));
}

function updateCartCount() {
  cartCount.textContent = String(
    cart.items.reduce((total, item) => total + item.quantity, 0),
  );
}

function cartSubtotalValue() {
  return (
    cart.items.reduce(
      (subtotalCents, item) =>
        subtotalCents + Math.round(Number(item.price) * 100) * item.quantity,
      0,
    ) / 100
  );
}

function clearCart() {
  cart = {
    restaurantId: null,
    restaurantName: "",
    minimumOrder: 0,
    deliveryFee: 0,
    acceptingOrders: true,
    items: [],
  };
  sessionStorage.removeItem("fooddash-cart");
  updateCartCount();
}

function addToCart(item, restaurant) {
  if (!item.available || !restaurant) return;
  if (cart.restaurantId && cart.restaurantId !== restaurant.id) {
    const shouldReplace = window.confirm(
      `Your cart contains items from ${cart.restaurantName}. Start a new cart with ${restaurant.name}?`,
    );
    if (!shouldReplace) return;
    clearCart();
  }
  if (!cart.restaurantId) {
    cart.restaurantId = restaurant.id;
    cart.restaurantName = restaurant.name;
    cart.minimumOrder = Number(restaurant.minimumOrder);
    cart.deliveryFee = Number(restaurant.deliveryFee);
    cart.acceptingOrders = restaurant.acceptingOrders;
  }

  const existingItem = cart.items.find((cartItem) => cartItem.id === item.id);
  if (existingItem) {
    if (existingItem.quantity >= 20) {
      pageAnnouncement.textContent = "The quantity limit for this item is 20.";
      return;
    }
    existingItem.quantity += 1;
  } else {
    cart.items.push({
      id: item.id,
      name: item.name,
      price: Number(item.price),
      available: item.available,
      quantity: 1,
    });
  }
  saveCart();
  updateCartCount();
  pageAnnouncement.textContent = `${item.name} added. Cart has ${cart.items.reduce((sum, line) => sum + line.quantity, 0)} items.`;
}

function renderCartContents() {
  updateCartCount();
  const hasItems = cart.items.length > 0;
  cartEmpty.hidden = hasItems;
  cartContent.hidden = !hasItems;
  cartRestaurant.textContent = hasItems ? cart.restaurantName : "";
  cartItems.replaceChildren();
  if (!hasItems) {
    placeOrderButton.disabled = true;
    return;
  }

  cart.items.forEach((item) => {
    const line = makeElement("article", "cart-item");
    const details = makeElement("div", "cart-item-details");
    details.append(makeElement("h3", "cart-item-name", item.name));
    details.append(
      makeElement(
        "p",
        "cart-item-price",
        `$${Number(item.price).toFixed(2)} each`,
      ),
    );

    const controls = makeElement("div", "quantity-controls");
    const decrement = makeElement("button", "quantity-button", "-");
    decrement.type = "button";
    decrement.dataset.cartAction = "decrement";
    decrement.dataset.itemId = item.id;
    decrement.disabled = item.quantity <= 1;
    decrement.setAttribute("aria-label", `Decrease ${item.name} quantity`);
    const quantity = makeElement(
      "span",
      "quantity-value",
      String(item.quantity),
    );
    const increment = makeElement("button", "quantity-button", "+");
    increment.type = "button";
    increment.dataset.cartAction = "increment";
    increment.dataset.itemId = item.id;
    increment.disabled = item.quantity >= 20;
    increment.setAttribute("aria-label", `Increase ${item.name} quantity`);
    const remove = makeElement("button", "remove-item-button", "Remove");
    remove.type = "button";
    remove.dataset.cartAction = "remove";
    remove.dataset.itemId = item.id;
    controls.append(decrement, quantity, increment, remove);
    line.append(details, controls);
    if (!item.available) {
      line.classList.add("is-unavailable");
      details.append(makeElement("span", "cart-warning", "Unavailable"));
    }
    cartItems.append(line);
  });

  const subtotal = cartSubtotalValue();
  const deliveryFee = Number(cart.deliveryFee);
  cartSubtotal.textContent = `$${subtotal.toFixed(2)}`;
  cartDeliveryFee.textContent = `$${deliveryFee.toFixed(2)}`;
  cartTotal.textContent = `$${(subtotal + deliveryFee).toFixed(2)}`;

  const unavailableItems = cart.items.filter((item) => !item.available);
  if (!cart.acceptingOrders) {
    cartRule.textContent =
      "This restaurant is closed and cannot accept orders.";
  } else if (unavailableItems.length > 0) {
    cartRule.textContent = `${unavailableItems.map((item) => item.name).join(", ")} must be removed before checkout.`;
  } else if (subtotal < Number(cart.minimumOrder)) {
    cartRule.textContent = `Add $${(Number(cart.minimumOrder) - subtotal).toFixed(2)} more to reach the minimum.`;
  } else {
    cartRule.textContent = "Minimum order reached.";
  }

  const address = checkoutForm.elements
    .namedItem("deliveryAddress")
    .value.trim();
  const addressIsValid = address.length >= 5 && address.length <= 200;
  const canCheckout = currentUser?.role === "CUSTOMER";
  if (
    cart.acceptingOrders &&
    unavailableItems.length === 0 &&
    subtotal >= Number(cart.minimumOrder) &&
    !addressIsValid
  ) {
    cartRule.textContent =
      "Enter a delivery address between 5 and 200 characters.";
  }
  if (
    cart.acceptingOrders &&
    unavailableItems.length === 0 &&
    subtotal >= Number(cart.minimumOrder) &&
    addressIsValid &&
    !canCheckout
  ) {
    cartRule.textContent = "Sign in as a customer to place this order.";
  }
  placeOrderButton.disabled =
    !cart.acceptingOrders ||
    unavailableItems.length > 0 ||
    subtotal < Number(cart.minimumOrder) ||
    !addressIsValid ||
    !canCheckout;
}

async function loadCartView() {
  const requestVersion = ++cartRequestVersion;
  checkoutStatus.textContent = "";
  if (cart.items.length === 0) {
    renderCartContents();
    return;
  }

  placeOrderButton.disabled = true;
  cartRule.textContent = "Checking current menu and restaurant status...";
  try {
    const response = await fetch(
      `./api/restaurants/${encodeURIComponent(cart.restaurantId)}/menu-items`,
    );
    if (!response.ok)
      throw new Error("Current menu details could not be loaded.");
    const currentItems = await response.json();
    if (requestVersion !== cartRequestVersion) return;
    const currentById = new Map(currentItems.map((item) => [item.id, item]));
    cart.items = cart.items.map((item) => {
      const currentItem = currentById.get(item.id);
      if (!currentItem) return { ...item, available: false };
      return {
        ...item,
        name: currentItem.name,
        price: Number(currentItem.price),
        available: currentItem.available,
      };
    });
    const currentRestaurant = allRestaurants?.find(
      (restaurant) => restaurant.id === cart.restaurantId,
    );
    if (currentRestaurant) {
      cart.restaurantName = currentRestaurant.name;
      cart.minimumOrder = Number(currentRestaurant.minimumOrder);
      cart.deliveryFee = Number(currentRestaurant.deliveryFee);
      cart.acceptingOrders = currentRestaurant.acceptingOrders;
    } else {
      cart.acceptingOrders = false;
    }
    saveCart();
    renderCartContents();
  } catch (error) {
    if (requestVersion === cartRequestVersion) {
      cartRule.textContent =
        "Could not verify the current menu. Checkout is unavailable.";
      checkoutStatus.textContent = cartRule.textContent;
    }
    console.error(error);
  }
}

function renderOrders(orders) {
  ordersList.replaceChildren();
  if (orders.length === 0) {
    ordersList.append(makeElement("p", "empty-message", "No orders yet."));
    return;
  }

  const steps = ["PLACED", "PREPARING", "OUT_FOR_DELIVERY", "DELIVERED"];
  const stepLabels = ["Placed", "Preparing", "On the way", "Delivered"];
  orders.forEach((order) => {
    const card = makeElement("article", "order-card");
    const header = makeElement("div", "order-card-header");
    const heading = makeElement("div", "order-heading");
    heading.append(makeElement("h3", "order-restaurant", order.restaurantName));
    heading.append(makeElement("p", "order-number", `Order #${order.id}`));
    const status = makeElement(
      "span",
      `order-status status-${order.status.toLowerCase().replaceAll("_", "-")}`,
      order.status.replaceAll("_", " "),
    );
    header.append(heading, status);
    card.append(header);

    if (order.status === "CANCELLED") {
      card.append(
        makeElement("p", "cancelled-message", "This order was cancelled."),
      );
    } else {
      const currentStep = steps.indexOf(order.status);
      const tracker = makeElement("ol", "status-tracker");
      steps.forEach((step, index) => {
        const stepNode = makeElement("li", "status-step");
        if (index < currentStep) stepNode.classList.add("is-complete");
        if (index === currentStep) stepNode.classList.add("is-current");
        stepNode.append(makeElement("span", "step-marker", ""));
        stepNode.append(makeElement("span", "step-label", stepLabels[index]));
        tracker.append(stepNode);
      });
      card.append(tracker);
    }

    const items = makeElement("ul", "order-items");
    order.items.forEach((item) => {
      items.append(
        makeElement(
          "li",
          "order-item-line",
          `${item.quantity} × ${item.name} · $${Number(item.unitPrice).toFixed(2)}`,
        ),
      );
    });
    const details = makeElement("div", "order-details");
    details.append(items);
    details.append(makeElement("p", "order-address", order.deliveryAddress));
    details.append(
      makeElement(
        "p",
        "order-total",
        `Total $${Number(order.totalAmount).toFixed(2)}`,
      ),
    );
    card.append(details);
    if (
      order.status === "PLACED" &&
      (currentUser?.role === "CUSTOMER" || isAdministrator())
    ) {
      const cancel = makeElement(
        "button",
        "cancel-order-button",
        "Cancel order",
      );
      cancel.type = "button";
      cancel.dataset.cancelOrderId = order.id;
      card.append(cancel);
    }
    const nextStatus = {
      PLACED: "PREPARING",
      PREPARING: "OUT_FOR_DELIVERY",
      OUT_FOR_DELIVERY: "DELIVERED",
    }[order.status];
    if (nextStatus && canManageMenu()) {
      const advance = makeElement(
        "button",
        "advance-order-button",
        `Advance to ${nextStatus.replaceAll("_", " ")}`,
      );
      advance.type = "button";
      advance.dataset.advanceOrderId = order.id;
      advance.dataset.nextStatus = nextStatus;
      card.append(advance);
    }
    ordersList.append(card);
  });
}

async function loadOrders() {
  const requestVersion = ++ordersRequestVersion;
  ordersStatus.textContent = "";
  if (!currentUser) {
    ordersList.replaceChildren(
      makeElement("p", "empty-message", "Sign in to view orders."),
    );
    return;
  }
  ordersList.replaceChildren(
    makeElement("p", "loading-message", "Loading orders..."),
  );
  try {
    const response = await fetch("./api/orders");
    if (!response.ok) throw new Error("Orders could not be loaded.");
    const orders = await response.json();
    if (requestVersion === ordersRequestVersion) renderOrders(orders);
  } catch (error) {
    if (requestVersion === ordersRequestVersion) {
      ordersList.replaceChildren(
        makeElement(
          "p",
          "error-message",
          "Orders could not be loaded. Try again.",
        ),
      );
    }
    console.error(error);
  }
}

restaurantFilters.addEventListener("change", async () => {
  try {
    await loadRestaurants();
  } catch (error) {
    restaurantList.replaceChildren(
      makeElement(
        "p",
        "error-message",
        "Restaurant filters could not be applied.",
      ),
    );
    console.error(error);
  }
});

restaurantList.addEventListener("click", (event) => {
  const menuButton = event.target.closest("[data-restaurant-id]");
  if (!menuButton) return;
  history.pushState(null, "", `#restaurant-${menuButton.dataset.restaurantId}`);
  renderCurrentView();
});

document.querySelector("#back-to-restaurants").addEventListener("click", () => {
  history.pushState(null, "", `${location.pathname}${location.search}`);
  renderCurrentView();
});

window.addEventListener("popstate", renderCurrentView);
window.addEventListener("hashchange", renderCurrentView);

categoryFilter.addEventListener("change", loadMenuItems);

cartItems.addEventListener("click", (event) => {
  const control = event.target.closest("[data-cart-action]");
  if (!control) return;
  const itemId = Number(control.dataset.itemId);
  const itemIndex = cart.items.findIndex((item) => item.id === itemId);
  if (itemIndex < 0) return;

  const item = cart.items[itemIndex];
  if (control.dataset.cartAction === "remove") {
    cart.items.splice(itemIndex, 1);
  } else if (control.dataset.cartAction === "increment" && item.quantity < 20) {
    item.quantity += 1;
  } else if (control.dataset.cartAction === "decrement" && item.quantity > 1) {
    item.quantity -= 1;
  }
  if (cart.items.length === 0) clearCart();
  else saveCart();
  checkoutStatus.textContent = "";
  renderCartContents();
});

document.querySelector("#continue-shopping").addEventListener("click", () => {
  if (cart.restaurantId) {
    history.pushState(null, "", `#restaurant-${cart.restaurantId}`);
  } else {
    history.pushState(null, "", `${location.pathname}${location.search}`);
  }
  renderCurrentView();
});

document.querySelector("#browse-restaurants").addEventListener("click", () => {
  history.pushState(null, "", `${location.pathname}${location.search}`);
  renderCurrentView();
});

checkoutForm.addEventListener("input", renderCartContents);
checkoutForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  checkoutStatus.textContent = "";
  if (placeOrderButton.disabled) {
    checkoutStatus.textContent =
      cartRule.textContent || "Add an eligible item before checkout.";
    return;
  }

  const orderRequest = {
    restaurantId: cart.restaurantId,
    deliveryAddress: checkoutForm.elements
      .namedItem("deliveryAddress")
      .value.trim(),
    notes: checkoutForm.elements.namedItem("notes").value.trim(),
    items: cart.items.map((item) => ({
      menuItemId: item.id,
      quantity: item.quantity,
    })),
  };
  placeOrderButton.disabled = true;
  try {
    const response = await fetch("./api/orders", {
      method: "POST",
      headers: csrfHeaders({ "Content-Type": "application/json" }),
      body: JSON.stringify(orderRequest),
    });
    const result = await response.json().catch(() => ({}));
    if (!response.ok) {
      checkoutStatus.textContent =
        result.message ?? "The order could not be placed.";
      return;
    }

    clearCart();
    checkoutForm.reset();
    pageAnnouncement.textContent = `Order ${result.id} placed.`;
    history.pushState(null, "", "#my-orders");
    renderCurrentView();
  } catch (error) {
    checkoutStatus.textContent =
      "The order could not be placed. Check the server and try again.";
    console.error(error);
  } finally {
    if (location.hash === "#cart" && cart.items.length > 0)
      renderCartContents();
  }
});

document.querySelector("#refresh-orders").addEventListener("click", loadOrders);
ordersList.addEventListener("click", async (event) => {
  const cancelButton = event.target.closest("[data-cancel-order-id]");
  if (!cancelButton || !window.confirm("Cancel this order?")) return;
  cancelButton.disabled = true;
  ordersStatus.textContent = "";
  try {
    const orderId = encodeURIComponent(cancelButton.dataset.cancelOrderId);
    const response = await fetch(`./api/orders/${orderId}/cancel`, {
      method: "POST",
      headers: csrfHeaders(),
    });
    const result = await response.json().catch(() => ({}));
    if (!response.ok) {
      ordersStatus.textContent =
        result.message ?? "The order could not be cancelled.";
      cancelButton.disabled = false;
      return;
    }
    ordersStatus.textContent = `Order ${result.id} cancelled.`;
    await loadOrders();
  } catch (error) {
    ordersStatus.textContent = "The order could not be cancelled. Try again.";
    cancelButton.disabled = false;
    console.error(error);
  }
});

ordersList.addEventListener("click", async (event) => {
  const advanceButton = event.target.closest("[data-advance-order-id]");
  if (!advanceButton) return;
  advanceButton.disabled = true;
  try {
    const response = await fetch(
      `./api/orders/${encodeURIComponent(advanceButton.dataset.advanceOrderId)}/status`,
      {
        method: "PATCH",
        headers: csrfHeaders({ "Content-Type": "application/json" }),
        body: JSON.stringify({ status: advanceButton.dataset.nextStatus }),
      },
    );
    const result = await response.json().catch(() => ({}));
    if (!response.ok) {
      ordersStatus.textContent =
        result.message ?? "Order status could not be advanced.";
      advanceButton.disabled = false;
      return;
    }
    ordersStatus.textContent = `Order ${result.id} advanced to ${result.status.replaceAll("_", " ")}.`;
    await loadOrders();
  } catch (error) {
    ordersStatus.textContent = "Order status could not be advanced. Try again.";
    advanceButton.disabled = false;
    console.error(error);
  }
});

updateCartCount();

function clearFormErrors() {
  restaurantForm.querySelectorAll(".field-error").forEach((error) => {
    error.textContent = "";
    error.hidden = true;
  });
  restaurantForm.querySelectorAll("[aria-invalid]").forEach((input) => {
    input.removeAttribute("aria-invalid");
  });
  formStatus.textContent = "";
}

function showFieldErrors(fieldErrors) {
  let firstInvalidField;
  Object.entries(fieldErrors).forEach(([field, message]) => {
    const input = restaurantForm.elements.namedItem(field);
    const error = document.getElementById(`${field}-error`);
    if (!input || !error) return;
    input.setAttribute("aria-invalid", "true");
    error.textContent = message;
    error.hidden = false;
    firstInvalidField ??= input;
  });
  firstInvalidField?.focus();
}

function openRestaurantEditor(restaurant = null) {
  editingRestaurantId = restaurant?.id ?? null;
  clearFormErrors();
  restaurantForm.reset();
  document.querySelector("#dialog-title").textContent = restaurant
    ? "Edit restaurant"
    : "New restaurant";
  restaurantForm.querySelector('[type="submit"]').textContent = restaurant
    ? "Save changes"
    : "Create restaurant";
  restaurantForm.elements.namedItem("acceptingOrders").checked =
    restaurant?.acceptingOrders ?? true;
  if (restaurant) {
    for (const field of [
      "name",
      "cuisine",
      "address",
      "phone",
      "minimumOrder",
      "deliveryFee",
    ]) {
      restaurantForm.elements.namedItem(field).value = restaurant[field] ?? "";
    }
  }
  restaurantDialog.showModal();
  restaurantForm.elements.namedItem(restaurant ? "name" : "name").focus();
}

async function deleteRestaurant(restaurant) {
  if (
    !window.confirm(
      `Delete ${restaurant.name}? Restaurants with past orders will be closed instead.`,
    )
  ) {
    return;
  }
  try {
    const response = await fetch(`./api/restaurants/${restaurant.id}`, {
      method: "DELETE",
      headers: csrfHeaders(),
    });
    const result = await response.json().catch(() => ({}));
    if (!response.ok)
      throw new Error(result.message ?? "Restaurant could not be deleted.");
    pageAnnouncement.textContent = result.message;
    await loadPageData(true);
  } catch (error) {
    pageAnnouncement.textContent = error.message;
    console.error(error);
  }
}

function openMenuItemEditor(item = null) {
  if (!canManageMenu() || !selectedRestaurant) return;
  editingMenuItemId = item?.id ?? null;
  menuItemForm.reset();
  menuItemStatus.textContent = "";
  document.querySelector("#menu-item-dialog-title").textContent = item
    ? "Edit menu item"
    : "Add menu item";
  if (item) {
    menuItemForm.elements.namedItem("name").value = item.name;
    menuItemForm.elements.namedItem("description").value =
      item.description ?? "";
    menuItemForm.elements.namedItem("category").value = item.category;
    menuItemForm.elements.namedItem("price").value = item.price;
    menuItemForm.elements.namedItem("available").checked = item.available;
  } else {
    menuItemForm.elements.namedItem("category").value = "MAIN";
    menuItemForm.elements.namedItem("available").checked = true;
  }
  menuItemDialog.showModal();
  menuItemForm.elements.namedItem("name").focus();
}

async function deleteMenuItem(item) {
  if (!selectedRestaurant || !canManageMenu()) return;
  if (
    !window.confirm(
      `Delete ${item.name}? Items in past orders will be made unavailable instead.`,
    )
  ) {
    return;
  }
  try {
    const response = await fetch(
      `./api/restaurants/${selectedRestaurant.id}/menu-items/${item.id}`,
      { method: "DELETE", headers: csrfHeaders() },
    );
    const result = await response.json().catch(() => ({}));
    if (!response.ok)
      throw new Error(result.message ?? "Menu item could not be deleted.");
    pageAnnouncement.textContent = result.message;
    await loadMenuItems();
  } catch (error) {
    menuItemStatus.textContent = error.message;
    console.error(error);
  }
}

document
  .querySelector("#open-restaurant-form")
  .addEventListener("click", () => {
    openRestaurantEditor();
  });

document
  .querySelector("#close-restaurant-form")
  .addEventListener("click", () => {
    restaurantDialog.close();
  });

document
  .querySelector("#cancel-restaurant-form")
  .addEventListener("click", () => {
    restaurantDialog.close();
  });

restaurantForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  clearFormErrors();

  const formData = new FormData(restaurantForm);
  const amountOrNull = (field) => {
    const value = formData.get(field);
    return value === "" ? null : value;
  };
  const restaurant = {
    name: formData.get("name"),
    cuisine: formData.get("cuisine"),
    address: formData.get("address"),
    phone: formData.get("phone").trim(),
    minimumOrder: amountOrNull("minimumOrder"),
    deliveryFee: amountOrNull("deliveryFee"),
    acceptingOrders:
      restaurantForm.elements.namedItem("acceptingOrders").checked,
  };

  try {
    const endpoint = editingRestaurantId
      ? `./api/restaurants/${editingRestaurantId}`
      : "./api/restaurants";
    const response = await fetch(endpoint, {
      method: editingRestaurantId ? "PUT" : "POST",
      headers: csrfHeaders({ "Content-Type": "application/json" }),
      body: JSON.stringify(restaurant),
    });
    const result = await response.json().catch(() => ({}));
    if (!response.ok) {
      showFieldErrors(result.fieldErrors ?? {});
      formStatus.textContent =
        result.message ?? "Check the form and try again.";
      return;
    }

    restaurantDialog.close();
    restaurantForm.reset();
    editingRestaurantId = null;
    pageAnnouncement.textContent = result.name
      ? `${result.name} saved.`
      : "Restaurant saved.";
    await loadPageData(true);
  } catch (error) {
    formStatus.textContent =
      "The restaurant could not be saved. Check the server and try again.";
    console.error(error);
  }
});

loginTrigger.addEventListener("click", () => {
  loginStatus.textContent = "";
  loginDialog.showModal();
  loginForm.elements.namedItem("username").focus();
});

document.querySelector("#close-login").addEventListener("click", () => {
  loginDialog.close();
});

loginForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  loginStatus.textContent = "";
  const credentials = Object.fromEntries(new FormData(loginForm));
  try {
    const response = await fetch("./api/auth/login", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(credentials),
    });
    const result = await response.json().catch(() => ({}));
    if (!response.ok) {
      loginStatus.textContent = result.message ?? "Sign-in failed.";
      return;
    }
    loginDialog.close();
    loginForm.reset();
    await loadPageData(true);
  } catch (error) {
    loginStatus.textContent = "Sign-in is unavailable. Try again.";
    console.error(error);
  }
});

document.querySelector("#new-menu-item").addEventListener("click", () => {
  openMenuItemEditor();
});

document
  .querySelector("#close-menu-item-dialog")
  .addEventListener("click", () => {
    menuItemDialog.close();
  });

document
  .querySelector("#cancel-menu-item-dialog")
  .addEventListener("click", () => {
    menuItemDialog.close();
  });

menuItemForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  menuItemStatus.textContent = "";
  if (!selectedRestaurant || !canManageMenu()) return;
  const formData = new FormData(menuItemForm);
  const item = {
    name: formData.get("name"),
    description: formData.get("description"),
    category: formData.get("category"),
    price: formData.get("price"),
    available: menuItemForm.elements.namedItem("available").checked,
  };
  const endpoint = `./api/restaurants/${selectedRestaurant.id}/menu-items${editingMenuItemId ? `/${editingMenuItemId}` : ""}`;
  try {
    const response = await fetch(endpoint, {
      method: editingMenuItemId ? "PUT" : "POST",
      headers: csrfHeaders({ "Content-Type": "application/json" }),
      body: JSON.stringify(item),
    });
    const result = await response.json().catch(() => ({}));
    if (!response.ok) {
      menuItemStatus.textContent =
        result.message ?? "Menu item could not be saved.";
      return;
    }
    menuItemDialog.close();
    menuItemForm.reset();
    editingMenuItemId = null;
    pageAnnouncement.textContent = `${result.name} saved.`;
    await loadMenuItems();
  } catch (error) {
    menuItemStatus.textContent = "Menu item could not be saved. Try again.";
    console.error(error);
  }
});

logoutTrigger.addEventListener("click", async () => {
  try {
    const response = await fetch("./api/auth/logout", {
      method: "POST",
      headers: csrfHeaders(),
    });
    if (!response.ok) throw new Error("Sign-out failed.");
    currentUser = null;
    csrfToken = null;
    await loadPageData(true);
  } catch (error) {
    pageAnnouncement.textContent = error.message;
    console.error(error);
  }
});

loadPageData();
