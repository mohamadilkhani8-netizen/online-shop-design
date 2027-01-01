package org.example.repository.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.example.model.entity.Cart;
import org.example.repository.CartRepository;

public final class MemoryCartRepository implements CartRepository {
    private final Map<UUID, Cart> rows = new HashMap<>();

    @Override
    public Optional<Cart> findByOwner(UUID ownerId) {
        return Optional.ofNullable(rows.get(ownerId));
    }

    @Override
    public void save(Cart value) {
        rows.put(value.getUserId(), value);
    }
}
