package org.example.repository.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.example.model.entity.User;
import org.example.model.valueobject.Email;
import org.example.model.valueobject.PhoneNumber;
import org.example.repository.UserRepository;

public final class MemoryUserRepository implements UserRepository {
    private final Map<UUID, User> rows = new HashMap<>();

    @Override
    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(rows.get(id));
    }

    @Override
    public Optional<User> findByIdentifier(String identifier) {
        return rows.values().stream().filter(user ->
                (user.getEmail() != null && user.getEmail().getValue().equalsIgnoreCase(identifier))
                || (user.getPhone() != null && user.getPhone().getValue().equals(identifier)))
                .findFirst();
    }

    @Override
    public Optional<User> findConflict(Email email, PhoneNumber phone, UUID excludedId) {
        return rows.values().stream()
                .filter(u -> !u.getId().equals(excludedId))
                .filter(u -> (email != null && email.equals(u.getEmail()))
                        || (phone != null && phone.equals(u.getPhone())))
                .findFirst();
    }

    @Override
    public void save(User value) {
        rows.put(value.getId(), value);
    }
}
