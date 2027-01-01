package org.example.repository;

import java.util.List;
import java.util.UUID;
import org.example.model.entity.Review;

/** Reviews grouped by product ID. */
public interface ReviewRepository {

    /**
     * US30–31. Append the supplied review to the associated product history.
     * No empty outcome for a write.
     * @throws DataAccessException if the write cannot complete
     */
    void append(Review review);

    /**
     * US30–32. Return only approved reviews of this product in submission order.
     * No matches return an empty list.
     * @throws DataAccessException if the read cannot complete
     */
    List<Review> approvedFor(UUID productId);
}
