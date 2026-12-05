package org.example.service;

import java.util.Map;
import java.util.UUID;
import org.example.model.entity.Cart;
import org.example.model.entity.Product;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.Quantity;

/**
 * Application Service coordinating shopping cart operations (US15-US19).
 */
public class CartService {

    private final Map<UUID, Cart> cartsByUserId;
    private final Map<UUID, Product> productsById;
    private final UserService userService;

    public CartService(
            Map<UUID, Cart> cartsByUserId,
            Map<UUID, Product> productsById,
            UserService userService) {
        if (cartsByUserId == null || productsById == null || userService == null) {
            throw new IllegalArgumentException("CartService dependencies cannot be null.");
        }
        this.cartsByUserId = cartsByUserId;
        this.productsById = productsById;
        this.userService = userService;
    }

    /**
     * Adds a product to the user's cart or increases its quantity if already present (US15).
     */
    public void addToCart(UUID userId, UUID productId, int quantityValue) {
        userService.getRequiredUser(userId);
        Product product = getRequiredProduct(productId);
        Quantity quantity = new Quantity(quantityValue);
        Cart cart = getOrCreateCart(userId);
        verifyCartOwnership(cart, userId);
        cart.addItem(product, quantity);
    }

    /**
     * Retrieves the authenticated user's cart (US16).
     */
    public Cart viewCart(UUID userId) {
        userService.getRequiredUser(userId);
        Cart cart = getOrCreateCart(userId);
        verifyCartOwnership(cart, userId);
        return cart;
    }

    /**
     * Changes the quantity of an item in the user's cart (US17).
     */
    public void changeItemQuantity(UUID userId, UUID productId, int newQuantityValue) {
        userService.getRequiredUser(userId);
        Product product = getRequiredProduct(productId);
        Quantity newQuantity = new Quantity(newQuantityValue);
        Cart cart = getOrCreateCart(userId);
        verifyCartOwnership(cart, userId);
        cart.updateItemQuantity(productId, newQuantity, product.getStock());
    }

    /**
     * Removes a product from the user's cart (US18).
     */
    public void removeProductFromCart(UUID userId, UUID productId) {
        userService.getRequiredUser(userId);
        Cart cart = getOrCreateCart(userId);
        verifyCartOwnership(cart, userId);
        cart.removeItem(productId);
    }

    /**
     * Clears all items from the user's cart (US19).
     */
    public void clearCart(UUID userId) {
        userService.getRequiredUser(userId);
        Cart cart = getOrCreateCart(userId);
        verifyCartOwnership(cart, userId);
        cart.clear();
    }

    public Money calculateCartTotal(UUID userId) {
        Cart cart = viewCart(userId);
        return cart.calculateTotal();
    }

    private Cart getOrCreateCart(UUID userId) {
        return cartsByUserId.computeIfAbsent(userId, id -> new Cart(UUID.randomUUID(), id));
    }

    private Product getRequiredProduct(UUID productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null.");
        }
        Product product = productsById.get(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found: " + productId);
        }
        return product;
    }

    private void verifyCartOwnership(Cart cart, UUID userId) {
        if (!cart.isOwnedBy(userId)) {
            throw new IllegalStateException("Access denied: User does not own this shopping cart.");
        }
    }
}
