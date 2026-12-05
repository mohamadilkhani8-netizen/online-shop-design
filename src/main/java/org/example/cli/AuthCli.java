package org.example.cli;

import java.util.Scanner;
import org.example.model.entity.Session;
import org.example.model.entity.User;
import org.example.service.AuthService;

/**
 * CLI handler for registration, login, logout, and password recovery (US1-US4).
 */
public class AuthCli {

    private final AuthService authService;
    private final Scanner scanner;

    public AuthCli(AuthService authService, Scanner scanner) {
        this.authService = authService;
        this.scanner = scanner;
    }

    public void handleRegister() {
        try {
            System.out.println("\n--- Guest Registration (US1) ---");
            System.out.print("Full Name: ");
            String fullName = scanner.nextLine();
            System.out.print("Email (leave blank if using phone only): ");
            String email = scanner.nextLine();
            System.out.print("Phone Number (leave blank if using email only): ");
            String phone = scanner.nextLine();
            System.out.print("Password (min 6 chars): ");
            String password = scanner.nextLine();

            User created = authService.registerGuest(fullName, email, phone, password);
            System.out.println("Registration successful! Account created: " + created.toSafeProfileString());
        } catch (RuntimeException e) {
            System.out.println("[Registration Error] " + e.getMessage());
        }
    }

    public String handleLogin() {
        try {
            System.out.println("\n--- User Login (US2) ---");
            System.out.print("Email or Phone Number: ");
            String identifier = scanner.nextLine();
            System.out.print("Password: ");
            String password = scanner.nextLine();

            Session session = authService.login(identifier, password);
            User user = authService.getAuthenticatedUser(session.getToken());
            System.out.println(
                    "Login successful! Welcome, "
                            + user.getFullName()
                            + " ("
                            + user.getRole()
                            + ").");
            return session.getToken();
        } catch (RuntimeException e) {
            System.out.println("[Login Failed] " + e.getMessage());
            return null;
        }
    }

    public void handleLogout(String sessionToken) {
        try {
            authService.logout(sessionToken);
            System.out.println("Logged out successfully (US3).");
        } catch (RuntimeException e) {
            System.out.println("[Logout Error] " + e.getMessage());
        }
    }

    public void handleForgotPassword() {
        try {
            System.out.println("\n--- Password Recovery (US4) ---");
            System.out.print("Enter your registered Email or Phone Number: ");
            String identifier = scanner.nextLine();
            String token = authService.requestPasswordRecovery(identifier);
            System.out.println("Recovery link/token sent! Your recovery token is: " + token);

            System.out.print("Enter Recovery Token: ");
            String inputToken = scanner.nextLine();
            System.out.print("Enter New Password (min 6 chars): ");
            String newPassword = scanner.nextLine();

            authService.resetPassword(inputToken, newPassword);
            System.out.println("Password has been reset successfully!");
        } catch (RuntimeException e) {
            System.out.println("[Password Recovery Error] " + e.getMessage());
        }
    }
}
