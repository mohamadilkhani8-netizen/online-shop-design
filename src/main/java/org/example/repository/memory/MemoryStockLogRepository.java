package org.example.repository.memory;

import java.util.ArrayList;
import java.util.List;
import org.example.repository.StockLogRepository;

public final class MemoryStockLogRepository implements StockLogRepository {
    private final List<String> entries = new ArrayList<>();

    @Override
    public void append(String entry) {
        entries.add(entry);
    }

    @Override
    public List<String> entries() {
        return List.copyOf(entries);
    }
}
