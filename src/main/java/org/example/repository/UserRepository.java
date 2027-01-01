package org.example.repository;

import java.util.Optional;
import java.util.UUID;
import org.example.model.entity.User;
import org.example.model.valueobject.Email;
import org.example.model.valueobject.PhoneNumber;

/** Customer and administrator identities. */
public interface UserRepository {

    /**
     * US3–7, US15–31, US33–36. Look up the user with this id.
     * No match returns Optional.empty().
     * @throws DataAccessException if the read cannot complete
     */
    Optional<User> findById(UUID id);

    /**
     * US2, US4. Find a trimmed email (case-insensitive) or exact phone number.
     * No match returns Optional.empty().
     * @throws DataAccessException if the read cannot complete
     */
    Optional<User> findByIdentifier(String identifier);

    /**
     * US1, US6. Find the first other account matching either non-null field. Null ID excludes nobody.
     * No match returns Optional.empty().
     * @throws DataAccessException if the read cannot complete
     */
    Optional<User> findConflict(Email email, PhoneNumber phone, UUID excludedId);

    /**
     * US1, US4–7 and bootstrap. Store the supplied user by id so subsequent reads see it.
     * No empty outcome for a write.
     * @throws DataAccessException if the write cannot complete
     */
    void save(User value);
}
