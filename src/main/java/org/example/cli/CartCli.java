package org.example.cli;

import java.util.List;
import java.util.Scanner;
import java.util.UUID;
import org.example.model.entity.Cart;
import org.example.model.valueobject.CartItem;
import org.example.service.CartService;

/**
 * CLI handler for shopping cart interactions (US15-US19).
 */
public class CartCli {

    private final CartService cartService;
    private final Scanner scanner;

    public CartCli(CartService cartService, Scanner scanner) {
        this.cartService = cartService;
        this.scanner = scanner;
    }

    public void showCartMenu(UUID userId) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Shopping Cart Menu (US15-US19) ---");
            System.out.println("1. View Cart & Total Amount (US16)");
            System.out.println("2. Add Product to Cart (US15)");
            System.out.println("3. Change Product Quantity in Cart (US17)");
            System.out.println("4. Remove Product from Cart (US18)");
            System.out.println("5. Clear Entire Cart (US19)");
            System.out.println("0. Back");
            System.out.print("Select option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> handleViewCart(userId);
                    case "2" -> handleAddToCart(userId);
                    case "3" -> handleChangeQuantity(userId);
                    case "4" -> handleRemoveFromCart(userId);
                    case "5" -> handleClearCart(userId);
                    case "0" -> back = true;
                    default -> System.out.println("Invalid option.");
                }
            } catch (RuntimeException e) {
                System.out.println("[Cart Error] " + e.getMessage());
            }
        }
    }

    public void handleViewCart(UUID userId) {
        Cart cart = cartService.viewCart(userId);
        List<CartItem> items = cart.getItems();
        if (items.isEmpty()) {
            System.out.println("Your shopping cart is empty. Total: " + cart.calculateTotal());
            return;
        }
        System.out.println("--- Your Shopping Cart ---");
        for (CartItem item : items) {
            System.out.println(" - " + item);
        }
        System.out.println("Calculated Cart Total: " + cart.calculateTotal());
    }

    private void handleAddToCart(UUID userId) {
        System.out.print("Enter Product UUID: ");
        UUID productId = UUID.fromString(scanner.nextLine().trim());
        System.out.print("Enter Quantity: ");
        int qty = Integer.parseInt(scanner.nextLine().trim());
        cartService.addToCart(userId, productId, qty);
        System.out.println("Product added to cart successfully.");
    }

    private void handleChangeQuantity(UUID userId) {
        System.out.print("Enter Product UUID in cart: ");
        UUID productId = UUID.fromString(scanner.nextLine().trim());
        System.out.print("Enter New Quantity (>= 1): ");
        int newQty = Integer.parseInt(scanner.nextLine().trim());
        cartService.changeItemQuantity(userId, productId, newQty);
        System.out.println("Item quantity updated.");
    }

    private void handleRemoveFromCart(UUID userId) {
        System.out.print("Enter Product UUID to remove: ");
        UUID productId = UUID.fromString(scanner.nextLine().trim());
        cartService.removeProductFromCart(userId, productId);
        System.out.println("Product removed from cart.");
    }

    private void handleClearCart(UUID userId) {
        cartService.clearCart(userId);
        System.out.println("Cart cleared. Total is now: " + cartService.calculateCartTotal(userId));
    }
}
