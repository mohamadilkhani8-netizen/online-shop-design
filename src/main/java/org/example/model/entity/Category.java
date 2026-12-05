package org.example.model.entity;

import java.util.Objects;
import java.util.UUID;

/**
 * Domain Entity representing a product category (US13, US14).
 */
public class Category {

    private final UUID id;
    private String name;
    private String description;
    private boolean active;

    public Category(UUID id, String name, String description) {
        if (id == null) {
            throw new IllegalArgumentException("Category ID cannot be null.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name cannot be empty (US13).");
        }
        this.id = id;
        this.name = name.trim();
        this.description = description != null ? description.trim() : "";
        this.active = true;
    }

    public void updateDetails(String newName, String newDescription) {
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        this.name = newName.trim();
        this.description = newDescription != null ? newDescription.trim() : "";
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Category category)) {
            return false;
        }
        return Objects.equals(id, category.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Category [%s] %s - %s", id, name, description);
    }
}
