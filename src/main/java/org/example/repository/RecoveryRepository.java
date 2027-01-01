package org.example.repository;

import java.util.Optional;
import java.util.UUID;

/** Single-use recovery codes. */
public interface RecoveryRepository {

    /**
     * US4. Find the account ID associated with a trimmed recovery code.
     * No match returns Optional.empty().
     * @throws DataAccessException if the read cannot complete
     */
    Optional<UUID> ownerOf(String code);

    /**
     * US4. Associate the generated code with this user ID.
     * No empty outcome for a write.
     * @throws DataAccessException if the write cannot complete
     */
    void issue(String code, UUID userId);

    /**
     * US4. Remove this code after reset. Removing an absent code is harmless.
     * No empty outcome for a write.
     * @throws DataAccessException if the write cannot complete
     */
    void remove(String code);
}
