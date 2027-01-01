package org.example.repository;

import java.util.Optional;
import org.example.model.entity.Session;

/** Login sessions indexed by opaque token. */
public interface SessionRepository {

    /**
     * US2–3. Read the session for the supplied token, even if expired.
     * No match returns Optional.empty().
     * @throws DataAccessException if the read cannot complete
     */
    Optional<Session> find(String token);

    /**
     * US2. Store the supplied session by token so subsequent reads see it.
     * No empty outcome for a write.
     * @throws DataAccessException if the write cannot complete
     */
    void save(Session value);

    /**
     * US3. Forget the supplied token. Repeated removal leaves it absent.
     * No empty outcome for a write.
     * @throws DataAccessException if the write cannot complete
     */
    void remove(String token);
}
