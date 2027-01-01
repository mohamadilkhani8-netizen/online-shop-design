package org.example.repository.memory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.example.model.entity.Category;
import org.example.repository.CategoryRepository;

public final class MemoryCategoryRepository implements CategoryRepository {
    private final Map<UUID, Category> rows = new HashMap<>();

    @Override
    public Optional<Category> findById(UUID id) {
        return Optional.ofNullable(rows.get(id));
    }

    @Override
    public List<Category> active() {
        return rows.values().stream().filter(Category::isActive).toList();
    }

    @Override
    public void save(Category value) {
        rows.put(value.getId(), value);
    }
}
