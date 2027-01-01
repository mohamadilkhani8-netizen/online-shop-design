package org.example.repository;

import org.example.model.entity.Payment;

/** Payment attempts are keyed by attempt ID, allowing a retry on the same order. */
public interface PaymentRepository {

    /**
     * US23–25. Store the supplied payment by id so subsequent reads see it.
     * No empty outcome for a write.
     * @throws DataAccessException if the write cannot complete
     */
    void save(Payment value);
}
