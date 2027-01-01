package org.example.service;

import java.util.List;
import java.util.UUID;
import org.example.model.entity.User;
import org.example.model.valueobject.Address;
import org.example.model.valueobject.Email;
import org.example.model.valueobject.PhoneNumber;
import org.example.repository.UserRepository;

/**
 * Application Service managing user profiles and shipping addresses (US5, US6, US7).
 */
public class UserService {

    private final UserRepository users;
    private final AuthService authService;

    public UserService(UserRepository users, AuthService authService) {
        if (users == null || authService == null) {
            throw new IllegalArgumentException("Dependencies cannot be null.");
        }
        this.users = users;
        this.authService = authService;
    }

    public User viewProfile(UUID userId) {
        return getRequiredUser(userId);
    }

    public void updateProfile(
            UUID userId, String newFullName, String newRawEmail, String newRawPhone) {
        User user = getRequiredUser(userId);
        Email email =
                (newRawEmail != null && !newRawEmail.isBlank())
                        ? new Email(newRawEmail)
                        : user.getEmail();
        PhoneNumber phone =
                (newRawPhone != null && !newRawPhone.isBlank())
                        ? new PhoneNumber(newRawPhone)
                        : user.getPhone();

        authService.ensureUniqueCredentials(email, phone, userId);
        user.updateProfile(newFullName, email, phone);
        users.save(user);
    }

    public void addAddress(UUID userId, Address address) {
        User user = getRequiredUser(userId);
        user.addAddress(address);
        users.save(user);
    }

    public void editAddress(UUID userId, int index, Address updatedAddress) {
        User user = getRequiredUser(userId);
        user.updateAddress(index, updatedAddress);
        users.save(user);
    }

    public void deleteAddress(UUID userId, int index) {
        User user = getRequiredUser(userId);
        user.removeAddress(index);
        users.save(user);
    }

    public List<Address> listAddresses(UUID userId) {
        User user = getRequiredUser(userId);
        return user.getAddresses();
    }

    public User getRequiredUser(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null.");
        }
        User user = users.findById(userId).orElse(null);
        if (user == null) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        return user;
    }

    public void requireAdmin(UUID userId, String deniedMessage) {
        if (!getRequiredUser(userId).isAdmin()) {
            throw new IllegalStateException(deniedMessage);
        }
    }
}
