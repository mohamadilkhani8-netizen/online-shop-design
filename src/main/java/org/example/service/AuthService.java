package org.example.service;

import java.util.UUID;
import org.example.model.entity.Session;
import org.example.model.entity.User;
import org.example.model.enums.UserRole;
import org.example.model.valueobject.Email;
import org.example.model.valueobject.PasswordHash;
import org.example.model.valueobject.PhoneNumber;
import org.example.repository.RecoveryRepository;
import org.example.repository.SessionRepository;
import org.example.repository.UserRepository;

/**
 * Application Service managing registration, authentication, logout, and password recovery (US1-US4).
 */
public class AuthService {

    private static final long DEFAULT_SESSION_MINUTES = 120L;

    private final UserRepository users;
    private final SessionRepository sessions;
    private final RecoveryRepository codes;

    public AuthService(UserRepository users, SessionRepository sessions, RecoveryRepository codes) {
        if (users == null || sessions == null || codes == null) {
            throw new IllegalArgumentException("Authentication repositories are required.");
        }
        this.users = users;
        this.sessions = sessions;
        this.codes = codes;
    }

    /**
     * Registers a new guest as a CUSTOMER (US1).
     */
    public User registerGuest(
            String fullName, String rawEmail, String rawPhone, String rawPassword) {
        Email email = (rawEmail != null && !rawEmail.isBlank()) ? new Email(rawEmail) : null;
        PhoneNumber phone =
                (rawPhone != null && !rawPhone.isBlank()) ? new PhoneNumber(rawPhone) : null;

        if (email == null && phone == null) {
            throw new IllegalArgumentException(
                    "Registration requires either a valid email or phone number (US1).");
        }
        ensureUniqueCredentials(email, phone, null);

        PasswordHash passwordHash = PasswordHash.fromRawPassword(rawPassword);
        User newUser =
                new User(
                        UUID.randomUUID(),
                        fullName,
                        email,
                        phone,
                        passwordHash,
                        UserRole.CUSTOMER);
        users.save(newUser);
        return newUser;
    }

    /**
     * Registers an admin account (used during bootstrap).
     */
    public User registerAdmin(
            String fullName, String rawEmail, String rawPhone, String rawPassword) {
        Email email = (rawEmail != null && !rawEmail.isBlank()) ? new Email(rawEmail) : null;
        PhoneNumber phone =
                (rawPhone != null && !rawPhone.isBlank()) ? new PhoneNumber(rawPhone) : null;
        ensureUniqueCredentials(email, phone, null);
        PasswordHash passwordHash = PasswordHash.fromRawPassword(rawPassword);
        User admin =
                new User(
                        UUID.randomUUID(), fullName, email, phone, passwordHash, UserRole.ADMIN);
        users.save(admin);
        return admin;
    }

    /**
     * Authenticates a user by email or phone number and password (US2).
     */
    public Session login(String identifier, String rawPassword) {
        if (identifier == null || identifier.isBlank()) {
            throw new IllegalArgumentException("Email or phone number cannot be empty (US2).");
        }
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty (US2).");
        }

        User user = users.findByIdentifier(identifier.trim()).orElse(null);
        if (user == null || !user.getPasswordHash().matches(rawPassword)) {
            throw new IllegalArgumentException("Invalid login credentials (US2).");
        }
        if (!user.isActive()) {
            throw new IllegalStateException("User account is deactivated.");
        }

        String token = "SES-" + UUID.randomUUID();
        Session session = new Session(token, user.getId(), DEFAULT_SESSION_MINUTES);
        sessions.save(session);
        return session;
    }

    /**
     * Terminates an active session (US3).
     */
    public void logout(String sessionToken) {
        if (sessionToken == null || sessionToken.isBlank()) {
            throw new IllegalArgumentException("Session token cannot be empty.");
        }
        Session session = sessions.find(sessionToken).orElse(null);
        if (session != null) {
            session.terminate();
            sessions.remove(sessionToken);
        }
    }

    /**
     * Initiates password recovery and generates a recovery token if the identifier exists (US4).
     */
    public String requestPasswordRecovery(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            throw new IllegalArgumentException("Email or phone number is required.");
        }
        User user = users.findByIdentifier(identifier.trim()).orElse(null);
        if (user == null) {
            throw new IllegalArgumentException(
                    "No registered user found with the provided email or phone number (US4).");
        }
        String recoveryToken =
                "REC-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        codes.issue(recoveryToken, user.getId());
        return recoveryToken;
    }

    /**
     * Resets the user's password using a valid recovery token (US4).
     */
    public void resetPassword(String recoveryToken, String newRawPassword) {
        if (recoveryToken == null || recoveryToken.isBlank()) {
            throw new IllegalArgumentException("Recovery token cannot be empty.");
        }
        UUID userId = codes.ownerOf(recoveryToken.trim()).orElse(null);
        if (userId == null) {
            throw new IllegalArgumentException("Invalid or expired recovery token.");
        }
        User user = users.findById(userId).orElse(null);
        if (user == null) {
            throw new IllegalStateException("User not found.");
        }
        user.changePassword(PasswordHash.fromRawPassword(newRawPassword));
        users.save(user);
        codes.remove(recoveryToken.trim());
    }

    /**
     * Returns the authenticated user for the given session token, or throws if unauthenticated.
     */
    public User getAuthenticatedUser(String sessionToken) {
        if (sessionToken == null || sessionToken.isBlank()) {
            throw new IllegalStateException("Access denied: User is not logged in (US3).");
        }
        Session session = sessions.find(sessionToken).orElse(null);
        if (session == null || !session.isValid()) {
            throw new IllegalStateException("Access denied: Session is invalid or expired (US3).");
        }
        User user = users.findById(session.getUserId()).orElse(null);
        if (user == null || !user.isActive()) {
            throw new IllegalStateException("Access denied: User account is not active.");
        }
        return user;
    }

    public void ensureUniqueCredentials(
            Email email, PhoneNumber phone, UUID excludeUserId) {
        users.findConflict(email, phone, excludeUserId).ifPresent(existing -> {
            if (email != null && email.equals(existing.getEmail())) {
                throw new IllegalArgumentException("Email is already registered: " + email.getValue());
            }
            throw new IllegalArgumentException("Phone number is already registered: " + phone.getValue());
        });
    }
}
