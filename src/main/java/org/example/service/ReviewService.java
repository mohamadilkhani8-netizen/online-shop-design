package org.example.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.example.model.entity.Product;
import org.example.model.entity.Review;
import org.example.model.entity.User;
import org.example.model.valueobject.Rating;

/**
 * Application Service managing product reviews and ratings (US30-US32).
 */
public class ReviewService {

    private final Map<UUID, List<Review>> reviewsByProductId;
    private final CatalogService catalogService;
    private final PurchaseHistory purchaseHistory;
    private final UserService userService;

    public ReviewService(
            Map<UUID, List<Review>> reviewsByProductId,
            CatalogService catalogService,
            PurchaseHistory purchaseHistory,
            UserService userService) {
        if (reviewsByProductId == null
                || catalogService == null
                || purchaseHistory == null
                || userService == null) {
            throw new IllegalArgumentException("ReviewService dependencies cannot be null.");
        }
        this.reviewsByProductId = reviewsByProductId;
        this.catalogService = catalogService;
        this.purchaseHistory = purchaseHistory;
        this.userService = userService;
    }

    /**
     * Submits a review and rating for a purchased product (US30, US31).
     */
    public Review submitReview(UUID userId, UUID productId, int ratingScore, String commentText) {
        User user = userService.getRequiredUser(userId);
        Product product = catalogService.getProductDetails(productId);

        if (!purchaseHistory.hasUserPurchasedProduct(userId, productId)) {
            throw new IllegalStateException(
                    "Only customers who have purchased this product can submit a review or rating (US30, US31).");
        }

        Rating rating = new Rating(ratingScore);
        Review review =
                new Review(
                        UUID.randomUUID(),
                        user.getId(),
                        user.getFullName(),
                        product.getId(),
                        rating,
                        commentText);

        List<Review> productReviews =
                reviewsByProductId.computeIfAbsent(productId, k -> new ArrayList<>());
        productReviews.add(review);

        recalculateProductRating(product, productReviews);
        return review;
    }

    /**
     * Returns all approved reviews for a product without exposing sensitive user info (US32).
     */
    public List<Review> getApprovedReviewsForProduct(UUID productId) {
        catalogService.getProductDetails(productId);
        List<Review> reviews = reviewsByProductId.getOrDefault(productId, List.of());
        return reviews.stream().filter(Review::isApproved).collect(Collectors.toList());
    }

    private void recalculateProductRating(Product product, List<Review> reviews) {
        List<Review> approved =
                reviews.stream().filter(Review::isApproved).collect(Collectors.toList());
        if (approved.isEmpty()) {
            product.updateRatingStats(0.0, 0);
            return;
        }
        double avg =
                approved.stream().mapToInt(r -> r.getRating().score()).average().orElse(0.0);
        product.updateRatingStats(avg, approved.size());
    }
}
