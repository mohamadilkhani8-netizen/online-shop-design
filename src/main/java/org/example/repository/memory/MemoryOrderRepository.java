package org.example.repository.memory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.example.model.entity.Order;
import org.example.model.enums.OrderStatus;
import org.example.repository.OrderRepository;

public final class MemoryOrderRepository implements OrderRepository {
    private final Map<UUID, Order> rows = new HashMap<>();

    @Override
    public Optional<Order> findById(UUID id) {
        return Optional.ofNullable(rows.get(id));
    }

    @Override
    public List<Order> byOwner(UUID ownerId) {
        return rows.values().stream().filter(o -> o.isOwnedBy(ownerId)).toList();
    }

    @Override
    public List<Order> byStatus(OrderStatus status) {
        return rows.values().stream()
                .filter(o -> status == null || o.getStatus() == status).toList();
    }

    @Override
    public boolean containsProduct(UUID ownerId, UUID productId, Set<OrderStatus> statuses) {
        return rows.values().stream().anyMatch(o -> o.isOwnedBy(ownerId)
                && statuses.contains(o.getStatus()) && o.containsProduct(productId));
    }

    @Override
    public void save(Order value) {
        rows.put(value.getId(), value);
    }
}
