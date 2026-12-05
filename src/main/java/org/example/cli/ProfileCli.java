package org.example.cli;

import java.util.List;
import java.util.Scanner;
import java.util.UUID;
import org.example.model.entity.User;
import org.example.model.valueobject.Address;
import org.example.model.valueobject.PhoneNumber;
import org.example.service.UserService;

/**
 * CLI handler for viewing/editing user profile and managing addresses (US5, US6, US7).
 */
public class ProfileCli {

    private final UserService userService;
    private final Scanner scanner;

    public ProfileCli(UserService userService, Scanner scanner) {
        this.userService = userService;
        this.scanner = scanner;
    }

    public void showProfileMenu(UUID userId) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Profile & Address Menu (US5-US7) ---");
            System.out.println("1. View Profile (US5)");
            System.out.println("2. Edit Profile (US6)");
            System.out.println("3. List Addresses (US7)");
            System.out.println("4. Add New Address (US7)");
            System.out.println("5. Edit Existing Address (US7)");
            System.out.println("6. Delete Address (US7)");
            System.out.println("0. Back");
            System.out.print("Select option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> handleViewProfile(userId);
                    case "2" -> handleEditProfile(userId);
                    case "3" -> handleListAddresses(userId);
                    case "4" -> handleAddAddress(userId);
                    case "5" -> handleEditAddress(userId);
                    case "6" -> handleDeleteAddress(userId);
                    case "0" -> back = true;
                    default -> System.out.println("Invalid option.");
                }
            } catch (RuntimeException e) {
                System.out.println("[Profile/Address Error] " + e.getMessage());
            }
        }
    }

    private void handleViewProfile(UUID userId) {
        User user = userService.viewProfile(userId);
        System.out.println("Profile Info: " + user.toSafeProfileString());
    }

    private void handleEditProfile(UUID userId) {
        System.out.print("New Full Name: ");
        String fullName = scanner.nextLine();
        System.out.print("New Email (or leave blank to keep current): ");
        String email = scanner.nextLine();
        System.out.print("New Phone Number (or leave blank to keep current): ");
        String phone = scanner.nextLine();
        userService.updateProfile(userId, fullName, email, phone);
        System.out.println("Profile updated successfully!");
    }

    public void handleListAddresses(UUID userId) {
        List<Address> addresses = userService.listAddresses(userId);
        if (addresses.isEmpty()) {
            System.out.println("No addresses registered.");
            return;
        }
        for (int i = 0; i < addresses.size(); i++) {
            System.out.println("[" + i + "] " + addresses.get(i).formatFullAddress());
        }
    }

    private void handleAddAddress(UUID userId) {
        Address address = promptForAddress();
        userService.addAddress(userId, address);
        System.out.println("Address added successfully.");
    }

    private void handleEditAddress(UUID userId) {
        handleListAddresses(userId);
        System.out.print("Enter address index to edit: ");
        int index = Integer.parseInt(scanner.nextLine().trim());
        Address updated = promptForAddress();
        userService.editAddress(userId, index, updated);
        System.out.println("Address updated successfully.");
    }

    private void handleDeleteAddress(UUID userId) {
        handleListAddresses(userId);
        System.out.print("Enter address index to delete: ");
        int index = Integer.parseInt(scanner.nextLine().trim());
        userService.deleteAddress(userId, index);
        System.out.println("Address deleted successfully.");
    }

    private Address promptForAddress() {
        System.out.print("Address Title (e.g., Home, Work): ");
        String title = scanner.nextLine();
        System.out.print("Recipient Full Name: ");
        String recipient = scanner.nextLine();
        System.out.print("Recipient Phone Number: ");
        String phone = scanner.nextLine();
        System.out.print("Country: ");
        String country = scanner.nextLine();
        System.out.print("City: ");
        String city = scanner.nextLine();
        System.out.print("Street Address: ");
        String street = scanner.nextLine();
        System.out.print("Postal Code: ");
        String postalCode = scanner.nextLine();
        System.out.print("Set as default address? (y/n): ");
        boolean isDefault = scanner.nextLine().trim().equalsIgnoreCase("y");

        return new Address(
                title,
                recipient,
                new PhoneNumber(phone),
                country,
                city,
                street,
                postalCode,
                isDefault);
    }
}
