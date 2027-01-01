package org.example.repository.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.valueobject.Money;
import org.example.repository.TransactionRepository;

public final class MemoryTransactionRepository implements TransactionRepository {
    private final Map<String, Money> rows = new HashMap<>();

    @Override
    public void record(String reference, Money amount) {
        rows.put(reference, amount);
    }

    @Override
    public Optional<Money> amountFor(String reference) {
        return Optional.ofNullable(rows.get(reference));
    }
}
