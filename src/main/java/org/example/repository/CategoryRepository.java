package org.example.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.example.model.entity.Category;

/** Catalog categories. */
public interface CategoryRepository {

    /**
     * US8–14, US33–34. Look up the category with this id.
     * No match returns Optional.empty().
     * @throws DataAccessException if the read cannot complete
     */
    Optional<Category> findById(UUID id);

    /**
     * US13. Return every currently active category without any input.
     * No matches return an empty list.
     * @throws DataAccessException if the read cannot complete
     */
    List<Category> active();

    /**
     * Category creation and bootstrap. Store the supplied category by id so subsequent reads see it.
     * No empty outcome for a write.
     * @throws DataAccessException if the write cannot complete
     */
    void save(Category value);
}
