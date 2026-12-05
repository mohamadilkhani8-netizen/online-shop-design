package org.example.model.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.example.model.enums.UserRole;
import org.example.model.valueobject.Address;
import org.example.model.valueobject.Email;
import org.example.model.valueobject.PasswordHash;
import org.example.model.valueobject.PhoneNumber;

/**
 * Domain Entity representing a registered User (Customer or Admin) (US1-US7).
 */
public class User {

    private final UUID id;
    private String fullName;
    private Email email;
    private PhoneNumber phone;
    private PasswordHash passwordHash;
    private UserRole role;
    private boolean active;
    private final LocalDateTime createdAt;
    private final List<Address> addresses;

    public User(
            UUID id,
            String fullName,
            Email email,
            PhoneNumber phone,
            PasswordHash passwordHash,
            UserRole role) {
        if (id == null) {
            throw new IllegalArgumentException("User ID cannot be null.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        if (email == null && phone == null) {
            throw new IllegalArgumentException(
                    "User must provide at least an email or a phone number.");
        }
        if (passwordHash == null) {
            throw new IllegalArgumentException("Password hash cannot be null.");
        }
        if (role == null) {
            throw new IllegalArgumentException("User role cannot be null.");
        }
        this.id = id;
        this.fullName = fullName.trim();
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.addresses = new ArrayList<>();
    }

    public void updateProfile(String newFullName, Email newEmail, PhoneNumber newPhone) {
        if (newFullName == null || newFullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        if (newEmail == null && newPhone == null) {
            throw new IllegalArgumentException(
                    "At least one contact method (email or phone) is required.");
        }
        this.fullName = newFullName.trim();
        this.email = newEmail;
        this.phone = newPhone;
    }

    public void changePassword(PasswordHash newPasswordHash) {
        if (newPasswordHash == null) {
            throw new IllegalArgumentException("New password hash cannot be null.");
        }
        this.passwordHash = newPasswordHash;
    }

    public void addAddress(Address address) {
        if (address == null) {
            throw new IllegalArgumentException("Address cannot be null.");
        }
        if (address.isDefaultAddress() || addresses.isEmpty()) {
            clearDefaultAddressFlags();
            addresses.add(address.withDefault(true));
        } else {
            addresses.add(address);
        }
    }

    public void updateAddress(int index, Address updatedAddress) {
        validateAddressIndex(index);
        if (updatedAddress == null) {
            throw new IllegalArgumentException("Updated address cannot be null.");
        }
        boolean wasDefault = addresses.get(index).isDefaultAddress();
        if (updatedAddress.isDefaultAddress()) {
            clearDefaultAddressFlags();
            addresses.set(index, updatedAddress);
        } else if (wasDefault) {
            // Editing the current default cannot leave the user without a default address.
            addresses.set(index, updatedAddress.withDefault(true));
        } else {
            addresses.set(index, updatedAddress);
        }
    }

    public void removeAddress(int index) {
        validateAddressIndex(index);
        Address removed = addresses.remove(index);
        if (removed.isDefaultAddress() && !addresses.isEmpty()) {
            addresses.set(0, addresses.get(0).withDefault(true));
        }
    }

    public List<Address> getAddresses() {
        return List.copyOf(addresses);
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean isAdmin() {
        return this.role == UserRole.ADMIN;
    }

    public UUID getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public Email getEmail() {
        return email;
    }

    public PhoneNumber getPhone() {
        return phone;
    }

    public PasswordHash getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Returns a safe profile representation that omits the password (US5).
     */
    public String toSafeProfileString() {
        return String.format(
                "User ID: %s | Name: %s | Email: %s | Phone: %s | Role: %s | Active: %s",
                id,
                fullName,
                email != null ? email : "N/A",
                phone != null ? phone : "N/A",
                role,
                active);
    }

    private void clearDefaultAddressFlags() {
        for (int i = 0; i < addresses.size(); i++) {
            Address current = addresses.get(i);
            if (current.isDefaultAddress()) {
                addresses.set(i, current.withDefault(false));
            }
        }
    }

    private void validateAddressIndex(int index) {
        if (index < 0 || index >= addresses.size()) {
            throw new IllegalArgumentException("Invalid address index: " + index);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof User user)) {
            return false;
        }
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
