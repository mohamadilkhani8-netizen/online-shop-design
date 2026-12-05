package org.example.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.example.model.entity.Cart;
import org.example.model.entity.Order;
import org.example.model.entity.Product;
import org.example.model.entity.User;
import org.example.model.enums.OrderStatus;
import org.example.model.valueobject.Address;
import org.example.model.valueobject.CartItem;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.OrderItem;

/**
 * Application Service managing order creation (checkout), customer order history,
 * and admin order management (US20-US22, US26, US27, US36).
 */
public class OrderService {

    private final Map<UUID, Order> ordersById;
    private final Map<UUID, Product> productsById;
    private final CartService cartService;
    private final UserService userService;

    public OrderService(
            Map<UUID, Order> ordersById,
            Map<UUID, Product> productsById,
            CartService cartService,
            UserService userService) {
        if (ordersById == null
                || productsById == null
                || cartService == null
                || userService == null) {
            throw new IllegalArgumentException("OrderService dependencies cannot be null.");
        }
        this.ordersById = ordersById;
        this.productsById = productsById;
        this.cartService = cartService;
        this.userService = userService;
    }

    /**
     * Previews the final payable amount of the user's cart before checkout (US22).
     */
    public Money previewCheckoutAmount(UUID userId) {
        Cart cart = cartService.viewCart(userId);
        if (cart.isEmpty()) {
            throw new IllegalStateException("Shopping cart is empty (US20).");
        }
        validateCartItemsStock(cart);
        // Both the cart preview and the order use the price captured when the item
        // was added to the cart. Later catalog price changes do not alter this quote.
        return cart.calculateTotal();
    }

    /**
     * Initiates checkout from the user's cart using a selected shipping address (US20, US21, US22).
     */
    public Order initiateCheckout(UUID userId, int addressIndex) {
        User user = userService.getRequiredUser(userId);
        Cart cart = cartService.viewCart(userId);
        if (cart.isEmpty()) {
            throw new IllegalStateException("Cannot checkout with an empty shopping cart (US20).");
        }

        List<Address> addresses = user.getAddresses();
        if (addresses.isEmpty()) {
            throw new IllegalStateException(
                    "Please add a shipping address before placing an order (US21).");
        }
        if (addressIndex < 0 || addressIndex >= addresses.size()) {
            throw new IllegalArgumentException("Invalid shipping address selection (US21).");
        }
        Address selectedAddress = addresses.get(addressIndex);

        validateCartItemsStock(cart);

        List<OrderItem> snapshotItems = new ArrayList<>();
        for (CartItem cartItem : cart.getItems()) {
            // Preserve the same price/name snapshot shown in the cart and checkout preview.
            // Live stock and product availability were already validated above.
            OrderItem orderItem =
                    new OrderItem(
                            cartItem.getProductId(),
                            cartItem.getProductName(),
                            cartItem.getUnitPrice(),
                            cartItem.getQuantity());
            snapshotItems.add(orderItem);
        }

        Order order = new Order(UUID.randomUUID(), userId, snapshotItems, selectedAddress);
        ordersById.put(order.getId(), order);
        cart.clear();
        return order;
    }

    /**
     * Lists all orders belonging to a specific customer (US26).
     */
    public List<Order> getUserOrders(UUID userId) {
        userService.getRequiredUser(userId);
        return ordersById.values().stream()
                .filter(o -> o.isOwnedBy(userId))
                .collect(Collectors.toList());
    }

    /**
     * Retrieves details of a specific order, enforcing ownership or admin role (US27).
     */
    public Order getOrderDetails(UUID requesterId, UUID orderId) {
        User requester = userService.getRequiredUser(requesterId);
        Order order = getRequiredOrder(orderId);
        if (!requester.isAdmin() && !order.isOwnedBy(requesterId)) {
            throw new IllegalStateException(
                    "Access denied: Order does not belong to this customer (US27).");
        }
        return order;
    }

    /**
     * Lists all store orders for Admin, optionally filtered by OrderStatus (US36).
     */
    public List<Order> getAllOrdersForAdmin(UUID adminId, OrderStatus statusFilter) {
        User admin = userService.getRequiredUser(adminId);
        if (!admin.isAdmin()) {
            throw new IllegalStateException(
                    "Access denied: Only admins can view all store orders (US36).");
        }
        return ordersById.values().stream()
                .filter(o -> statusFilter == null || o.getStatus() == statusFilter)
                .collect(Collectors.toList());
    }

    /**
     * Checks whether a user has at least one PAID or SHIPPED order containing the product (US30, US31).
     */
    public boolean hasUserPurchasedProduct(UUID userId, UUID productId) {
        return ordersById.values().stream()
                .filter(o -> o.isOwnedBy(userId))
                .filter(
                        o ->
                                o.getStatus() == OrderStatus.PAID
                                        || o.getStatus() == OrderStatus.SHIPPED)
                .anyMatch(o -> o.containsProduct(productId));
    }

    public Order getRequiredOrder(UUID orderId) {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null.");
        }
        Order order = ordersById.get(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order does not exist: " + orderId);
        }
        return order;
    }

    private void validateCartItemsStock(Cart cart) {
        for (CartItem item : cart.getItems()) {
            Product product = productsById.get(item.getProductId());
            if (product == null || !product.isPurchasable()) {
                throw new IllegalStateException(
                        "Product '" + item.getProductName() + "' is no longer available (US20).");
            }
            if (!product.hasEnoughStock(item.getQuantity().value())) {
                throw new IllegalStateException(
                        "Insufficient stock for product '"
                                + product.getName()
                                + "'. Available: "
                                + product.getStock());
            }
        }
    }
}
