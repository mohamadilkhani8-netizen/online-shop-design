package org.example.model.valueobject;

import java.util.Objects;

/**
 * Immutable Value Object representing a customer's shipping address (US7, US21).
 */
public final class Address {

    private final String title;
    private final String recipientName;
    private final PhoneNumber phoneNumber;
    private final String country;
    private final String city;
    private final String streetAddress;
    private final String postalCode;
    private final boolean defaultAddress;

    public Address(
            String title,
            String recipientName,
            PhoneNumber phoneNumber,
            String country,
            String city,
            String streetAddress,
            String postalCode,
            boolean defaultAddress) {
        validateNonBlank(title, "Address title");
        validateNonBlank(recipientName, "Recipient name");
        if (phoneNumber == null) {
            throw new IllegalArgumentException("Recipient phone number cannot be null.");
        }
        validateNonBlank(country, "Country");
        validateNonBlank(city, "City");
        validateNonBlank(streetAddress, "Street address");
        validateNonBlank(postalCode, "Postal code");

        this.title = title.trim();
        this.recipientName = recipientName.trim();
        this.phoneNumber = phoneNumber;
        this.country = country.trim();
        this.city = city.trim();
        this.streetAddress = streetAddress.trim();
        this.postalCode = postalCode.trim();
        this.defaultAddress = defaultAddress;
    }

    public Address withDefault(boolean isDefault) {
        return new Address(
                this.title,
                this.recipientName,
                this.phoneNumber,
                this.country,
                this.city,
                this.streetAddress,
                this.postalCode,
                isDefault);
    }

    public String formatFullAddress() {
        String defaultBadge = defaultAddress ? " [DEFAULT]" : "";
        return String.format(
                "%s%s - Recipient: %s (%s) | %s, %s, %s | Postal Code: %s",
                title,
                defaultBadge,
                recipientName,
                phoneNumber,
                country,
                city,
                streetAddress,
                postalCode);
    }

    public String getTitle() {
        return title;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public PhoneNumber getPhoneNumber() {
        return phoneNumber;
    }

    public String getCountry() {
        return country;
    }

    public String getCity() {
        return city;
    }

    public String getStreetAddress() {
        return streetAddress;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public boolean isDefaultAddress() {
        return defaultAddress;
    }

    private static void validateNonBlank(String field, String fieldName) {
        if (field == null || field.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Address address)) {
            return false;
        }
        return defaultAddress == address.defaultAddress
                && Objects.equals(title, address.title)
                && Objects.equals(recipientName, address.recipientName)
                && Objects.equals(phoneNumber, address.phoneNumber)
                && Objects.equals(country, address.country)
                && Objects.equals(city, address.city)
                && Objects.equals(streetAddress, address.streetAddress)
                && Objects.equals(postalCode, address.postalCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                title,
                recipientName,
                phoneNumber,
                country,
                city,
                streetAddress,
                postalCode,
                defaultAddress);
    }

    @Override
    public String toString() {
        return formatFullAddress();
    }
}
