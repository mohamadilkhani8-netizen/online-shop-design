package org.example.repository;

import java.util.Optional;
import org.example.model.valueobject.Money;

/** Successful references from the simulated payment gateway. */
public interface TransactionRepository {

    /**
     * US23, US25. Remember the amount charged under this gateway reference.
     * No empty outcome for a write.
     * @throws DataAccessException if the write cannot complete
     */
    void record(String reference, Money amount);

    /**
     * US25. Look up the amount for this reference without charging again.
     * No match returns Optional.empty().
     * @throws DataAccessException if the read cannot complete
     */
    Optional<Money> amountFor(String reference);
}
