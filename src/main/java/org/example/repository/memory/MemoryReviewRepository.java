package org.example.repository.memory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.example.model.entity.Review;
import org.example.repository.ReviewRepository;

public final class MemoryReviewRepository implements ReviewRepository {
    private final Map<UUID, List<Review>> rows = new HashMap<>();

    @Override
    public void append(Review review) {
        rows.computeIfAbsent(review.getProductId(), id -> new ArrayList<>()).add(review);
    }

    @Override
    public List<Review> approvedFor(UUID productId) {
        return rows.getOrDefault(productId, List.of()).stream()
                .filter(Review::isApproved).toList();
    }
}
