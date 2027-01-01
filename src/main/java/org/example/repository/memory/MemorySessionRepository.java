package org.example.repository.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.example.model.entity.Session;
import org.example.repository.SessionRepository;

public final class MemorySessionRepository implements SessionRepository {
    private final Map<String, Session> rows = new HashMap<>();

    @Override
    public Optional<Session> find(String token) {
        return Optional.ofNullable(rows.get(token));
    }

    @Override
    public void save(Session value) {
        rows.put(value.getToken(), value);
    }

    @Override
    public void remove(String token) {
        rows.remove(token);
    }
}
