package org.example.service;

import java.util.List;
import java.util.UUID;
import org.example.model.entity.Product;
import org.example.model.entity.Review;
import org.example.model.entity.User;
import org.example.model.valueobject.Rating;
import org.example.repository.ProductRepository;
import org.example.repository.ReviewRepository;

/**
 * Application Service managing product reviews and ratings (US30-US32).
 */
public class ReviewService {

    private final ReviewRepository reviews;
    private final ProductRepository products;
    private final CatalogService catalogService;
    private final PurchaseHistory purchaseHistory;
    private final UserService userService;

    public ReviewService(
            ReviewRepository reviews,
            ProductRepository products,
            CatalogService catalogService,
            PurchaseHistory purchaseHistory,
            UserService userService) {
        if (products == null
                || reviews == null
                || catalogService == null
                || purchaseHistory == null
                || userService == null) {
            throw new IllegalArgumentException("ReviewService dependencies cannot be null.");
        }
        this.reviews = reviews;
        this.products = products;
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

        reviews.append(review);
        List<Review> approved = reviews.approvedFor(productId);
        double average = approved.stream().mapToInt(r -> r.getRating().score()).average().orElse(0.0);
        product.updateRatingStats(average, approved.size());
        products.save(product);
        return review;
    }

    public List<Review> getApprovedReviewsForProduct(UUID productId) {
        catalogService.getProductDetails(productId);
        return reviews.approvedFor(productId);
    }
}
