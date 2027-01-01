package org.example.cli;

import java.util.Scanner;
import org.example.model.entity.User;
import org.example.service.AuthService;

/**
 * Top-level CLI router dispatching Guest, Customer, and Admin menus.
 */
public class MainMenuCli {

    private final AuthService authService;
    private final AuthCli authCli;
    private final ProfileCli profileCli;
    private final CatalogCli catalogCli;
    private final CartCli cartCli;
    private final OrderCli orderCli;
    private final AdminCli adminCli;
    private final Scanner scanner;
    private String currentSessionToken;

    public MainMenuCli(
            AuthService authService,
            AuthCli authCli,
            ProfileCli profileCli,
            CatalogCli catalogCli,
            CartCli cartCli,
            OrderCli orderCli,
            AdminCli adminCli,
            Scanner scanner) {
        this.authService = authService;
        this.authCli = authCli;
        this.profileCli = profileCli;
        this.catalogCli = catalogCli;
        this.cartCli = cartCli;
        this.orderCli = orderCli;
        this.adminCli = adminCli;
        this.scanner = scanner;
    }

    public void start() {
        boolean running = true;
        System.out.println("====================================================");
        System.out.println("   Welcome to the Online Shop Management System     ");
        System.out.println("====================================================");

        while (running) {
            User currentUser;
            try {
                currentUser = getLoggedInUserOrNull();
            } catch (RuntimeException failure) {
                System.out.println("[Session Error] " + failure.getMessage());
                return;
            }
            if (currentUser == null) {
                running = showGuestMenu();
            } else if (currentUser.isAdmin()) {
                running = showAdminMainMenu(currentUser);
            } else {
                running = showCustomerMainMenu(currentUser);
            }
        }
        System.out.println("Thank you for using Online Shop. Goodbye!");
    }

    private boolean showGuestMenu() {
        System.out.println("\n=== Main Menu (Guest) ===");
        System.out.println("1. Register New Account (US1)");
        System.out.println("2. Login (US2)");
        System.out.println("3. Forgot Password (US4)");
        System.out.println("4. Browse Products & Categories (US8-US14, US32)");
        System.out.println("0. Exit");
        System.out.print("Select option: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1" -> authCli.handleRegister();
            case "2" -> this.currentSessionToken = authCli.handleLogin();
            case "3" -> authCli.handleForgotPassword();
            case "4" -> catalogCli.showCatalogMenu(null);
            case "0" -> {
                return false;
            }
            default -> System.out.println("Invalid option.");
        }
        return true;
    }

    private boolean showCustomerMainMenu(User customer) {
        System.out.println("\n=== Customer Menu (" + customer.getFullName() + ") ===");
        System.out.println("1. Browse Catalog, Search, Filter & Reviews (US8-US14, US30-US32)");
        System.out.println("2. Shopping Cart (US15-US19)");
        System.out.println("3. Checkout, Payment & My Orders (US20-US27)");
        System.out.println("4. Profile & Shipping Addresses (US5-US7)");
        System.out.println("5. Logout (US3)");
        System.out.println("0. Exit");
        System.out.print("Select option: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1" -> catalogCli.showCatalogMenu(customer.getId());
            case "2" -> cartCli.showCartMenu(customer.getId());
            case "3" -> orderCli.showOrderMenu(customer.getId());
            case "4" -> profileCli.showProfileMenu(customer.getId());
            case "5" -> {
                authCli.handleLogout(currentSessionToken);
                currentSessionToken = null;
            }
            case "0" -> {
                return false;
            }
            default -> System.out.println("Invalid option.");
        }
        return true;
    }

    private boolean showAdminMainMenu(User admin) {
        System.out.println("\n=== Admin Menu (" + admin.getFullName() + ") ===");
        System.out.println("1. Admin Panel (Products, Inventory, All Orders) (US28-US29, US33-US36)");
        System.out.println("2. Browse Catalog & Reviews (US8-US14, US32)");
        System.out.println("3. My Profile (US5-US6)");
        System.out.println("4. Logout (US3)");
        System.out.println("0. Exit");
        System.out.print("Select option: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1" -> adminCli.showAdminMenu(admin.getId());
            case "2" -> catalogCli.showCatalogMenu(admin.getId());
            case "3" -> profileCli.showProfileMenu(admin.getId());
            case "4" -> {
                authCli.handleLogout(currentSessionToken);
                currentSessionToken = null;
            }
            case "0" -> {
                return false;
            }
            default -> System.out.println("Invalid option.");
        }
        return true;
    }

    private User getLoggedInUserOrNull() {
        if (currentSessionToken == null) {
            return null;
        }
        try {
            return authService.getAuthenticatedUser(currentSessionToken);
        } catch (IllegalStateException e) {
            currentSessionToken = null;
            return null;
        }
    }
}
