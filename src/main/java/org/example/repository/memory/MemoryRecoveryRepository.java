package org.example.repository.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.example.repository.RecoveryRepository;

public final class MemoryRecoveryRepository implements RecoveryRepository {
    private final Map<String, UUID> rows = new HashMap<>();

    @Override
    public Optional<UUID> ownerOf(String code) {
        return Optional.ofNullable(rows.get(code));
    }

    @Override
    public void issue(String code, UUID userId) {
        rows.put(code, userId);
    }

    @Override
    public void remove(String code) {
        rows.remove(code);
    }
}
