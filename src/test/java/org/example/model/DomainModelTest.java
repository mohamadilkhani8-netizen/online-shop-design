package org.example.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.example.model.entity.Cart;
import org.example.model.entity.Product;
import org.example.model.entity.User;
import org.example.model.enums.UserRole;
import org.example.model.valueobject.Address;
import org.example.model.valueobject.Email;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.PasswordHash;
import org.example.model.valueobject.PhoneNumber;
import org.example.model.valueobject.Quantity;
import org.example.model.valueobject.Rating;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for Domain Layer (Value Objects, Entities, and Cart ADT invariants).
 */
class DomainModelTest {

    @Test
    void moneyShouldRejectNegativeAmountsAndSupportArithmetic() {
        assertThrows(IllegalArgumentException.class, () -> Money.of(-100));

        Money m1 = Money.of(150000);
        Money m2 = Money.of(50000);
        assertEquals(Money.of(200000), m1.add(m2));
        assertEquals(Money.of(100000), m1.subtract(m2));
        assertEquals(Money.of(450000), m1.multiply(3));
    }

    @Test
    void emailAndPhoneNumberShouldValidateFormat() {
        assertThrows(IllegalArgumentException.class, () -> new Email("invalid-email"));
        Email validEmail = new Email("Student@AUT.ac.ir");
        assertEquals("student@aut.ac.ir", validEmail.getValue());

        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber("123"));
        PhoneNumber validPhone = new PhoneNumber("0912-345-6789");
        assertEquals("09123456789", validPhone.getValue());
    }

    @Test
    void quantityAndRatingShouldEnforceBounds() {
        assertThrows(IllegalArgumentException.class, () -> new Quantity(0));
        assertThrows(IllegalArgumentException.class, () -> new Quantity(-5));
        assertEquals(5, new Quantity(2).add(new Quantity(3)).value());

        assertThrows(IllegalArgumentException.class, () -> new Rating(0));
        assertThrows(IllegalArgumentException.class, () -> new Rating(6));
        assertEquals(5, new Rating(5).score());
    }

    @Test
    void passwordHashShouldEncryptAndMatchRawPassword() {
        PasswordHash hash = PasswordHash.fromRawPassword("secret123");
        assertTrue(hash.matches("secret123"));
        assertFalse(hash.matches("wrongpass"));
        assertEquals("[PROTECTED_PASSWORD_HASH]", hash.toString());
    }

    @Test
    void cartAdtShouldMaintainInvariantsAndPreventRepExposure() {
        UUID userId = UUID.randomUUID();
        Cart cart = new Cart(UUID.randomUUID(), userId);
        Product laptop =
                new Product(
                        UUID.randomUUID(),
                        "Laptop",
                        "Gaming Laptop",
                        "Asus",
                        Money.of(50000000),
                        5,
                        UUID.randomUUID());

        // Add new item (US15)
        cart.addItem(laptop, new Quantity(2));
        assertEquals(1, cart.getItems().size());
        assertEquals(Money.of(100000000), cart.calculateTotal());

        // Adding same product increases quantity (US15 alternative flow)
        cart.addItem(laptop, new Quantity(1));
        assertEquals(3, cart.getItems().get(0).getQuantity().value());
        assertEquals(Money.of(150000000), cart.calculateTotal());

        // Exceeding stock throws exception
        assertThrows(
                IllegalArgumentException.class, () -> cart.addItem(laptop, new Quantity(3)));

        // Defensive copy prevents Rep Exposure
        assertThrows(
                UnsupportedOperationException.class, () -> cart.getItems().clear());

        // Clear cart sets count and total to zero (US19)
        cart.clear();
        assertTrue(cart.isEmpty());
        assertEquals(Money.zero(), cart.calculateTotal());
    }

    @Test
    void userAddressManagementShouldMaintainDefaultAddress() {
        User user =
                new User(
                        UUID.randomUUID(),
                        "Mohammad Hossein",
                        new Email("mh@aut.ac.ir"),
                        new PhoneNumber("09121112233"),
                        PasswordHash.fromRawPassword("pass123"),
                        UserRole.CUSTOMER);

        Address a1 =
                new Address(
                        "Home",
                        "Mohammad Hossein",
                        new PhoneNumber("09121112233"),
                        "Iran",
                        "Tehran",
                        "Hafez St",
                        "1111111111",
                        false);
        Address a2 =
                new Address(
                        "Dorm",
                        "Mohammad Hossein",
                        new PhoneNumber("09121112233"),
                        "Iran",
                        "Tehran",
                        "Valiasr St",
                        "2222222222",
                        true);

        user.addAddress(a1);
        assertTrue(user.getAddresses().get(0).isDefaultAddress());

        user.addAddress(a2);
        assertFalse(user.getAddresses().get(0).isDefaultAddress());
        assertTrue(user.getAddresses().get(1).isDefaultAddress());

        // Editing the default address with default=false keeps exactly one default.
        user.updateAddress(1, a2.withDefault(false));
        assertFalse(user.getAddresses().get(0).isDefaultAddress());
        assertTrue(user.getAddresses().get(1).isDefaultAddress());

        // Switching the default explicitly clears the previous default.
        user.updateAddress(0, a1.withDefault(true));
        assertTrue(user.getAddresses().get(0).isDefaultAddress());
        assertFalse(user.getAddresses().get(1).isDefaultAddress());
        user.updateAddress(0, a1.withDefault(false));
        assertTrue(user.getAddresses().get(0).isDefaultAddress());
    }
}
