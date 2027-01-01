package org.example.repository.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.example.model.entity.Payment;
import org.example.repository.PaymentRepository;

public final class MemoryPaymentRepository implements PaymentRepository {
    private final Map<UUID, Payment> rows = new HashMap<>();

    @Override
    public void save(Payment value) {
        rows.put(value.getId(), value);
    }
}
