package org.example.cli;

import java.util.List;
import java.util.Scanner;
import java.util.UUID;
import org.example.model.entity.Category;
import org.example.model.entity.Product;
import org.example.model.entity.Review;
import org.example.model.enums.ProductSortOption;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.ProductFilterCriteria;
import org.example.model.valueobject.Rating;
import org.example.service.CatalogService;
import org.example.service.ReviewService;

/**
 * CLI handler for viewing products, product details, search, filter, sort, categories,
 * and viewing/submitting reviews (US8-US14, US30-US32).
 */
public class CatalogCli {

    private final CatalogService catalogService;
    private final ReviewService reviewService;
    private final Scanner scanner;

    public CatalogCli(
            CatalogService catalogService, ReviewService reviewService, Scanner scanner) {
        this.catalogService = catalogService;
        this.reviewService = reviewService;
        this.scanner = scanner;
    }

    public void showCatalogMenu(UUID loggedInUserId) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Product Catalog & Categories Menu (US8-US14, US30-US32) ---");
            System.out.println("1. View Active Products (US8)");
            System.out.println("2. View Product Details & Reviews (US9, US32)");
            System.out.println("3. Search Products by Keyword (US10)");
            System.out.println("4. Filter & Sort Products (US11, US12)");
            System.out.println("5. View Categories & Category Products (US13, US14)");
            if (loggedInUserId != null) {
                System.out.println("6. Submit Review & Rating for Purchased Product (US30, US31)");
            }
            System.out.println("0. Back");
            System.out.print("Select option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> printProducts(catalogService.listActiveProducts());
                    case "2" -> handleViewProductDetails();
                    case "3" -> handleSearchProducts();
                    case "4" -> handleFilterAndSortProducts();
                    case "5" -> handleCategoriesFlow();
                    case "6" -> {
                        if (loggedInUserId != null) {
                            handleSubmitReview(loggedInUserId);
                        } else {
                            System.out.println("Please log in first.");
                        }
                    }
                    case "0" -> back = true;
                    default -> System.out.println("Invalid option.");
                }
            } catch (RuntimeException e) {
                System.out.println("[Catalog Error] " + e.getMessage());
            }
        }
    }

    public void printProducts(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No matching products found.");
            return;
        }
        System.out.println("--- Products List ---");
        for (Product product : products) {
            System.out.println(product);
        }
    }

    private void handleViewProductDetails() {
        System.out.print("Enter Product UUID: ");
        UUID productId = UUID.fromString(scanner.nextLine().trim());
        Product p = catalogService.getVisibleProductDetails(productId);
        Category cat = catalogService.getCategoryById(p.getCategoryId());

        System.out.println("\n=== Product Details (US9) ===");
        System.out.println("ID:          " + p.getId());
        System.out.println("Name:        " + p.getName());
        System.out.println("Brand:       " + p.getBrand());
        System.out.println("Category:    " + (cat != null ? cat.getName() : p.getCategoryId()));
        System.out.println("Description: " + p.getDescription());
        System.out.println("Price:       " + p.getPrice());
        System.out.println("Stock:       " + p.getStock());
        System.out.println("Purchasable: " + p.isPurchasable());
        System.out.printf("Rating:      %.1f / 5.0 (%d reviews)%n", p.getAverageRating(), p.getReviewCount());

        List<Review> reviews = reviewService.getApprovedReviewsForProduct(productId);
        System.out.println("--- Customer Reviews (US32) ---");
        if (reviews.isEmpty()) {
            System.out.println("No reviews yet.");
        } else {
            for (Review review : reviews) {
                System.out.println(" * " + review.getPublicView());
            }
        }
    }

    private void handleSearchProducts() {
        System.out.print("Enter search phrase (max 100 chars): ");
        String query = scanner.nextLine();
        List<Product> results = catalogService.searchProducts(query);
        printProducts(results);
    }

    private void handleFilterAndSortProducts() {
        System.out.print("Filter by Category UUID (leave blank for all): ");
        String catStr = scanner.nextLine().trim();
        UUID categoryId = catStr.isEmpty() ? null : UUID.fromString(catStr);

        System.out.print("Minimum Price (leave blank for none): ");
        String minStr = scanner.nextLine().trim();
        Money minPrice = minStr.isEmpty() ? null : Money.of(Double.parseDouble(minStr));

        System.out.print("Maximum Price (leave blank for none): ");
        String maxStr = scanner.nextLine().trim();
        Money maxPrice = maxStr.isEmpty() ? null : Money.of(Double.parseDouble(maxStr));

        System.out.print("Brand (leave blank for all): ");
        String brand = scanner.nextLine().trim();

        System.out.print("Minimum Rating 1-5 (leave blank for none): ");
        String ratingStr = scanner.nextLine().trim();
        Rating minRating = ratingStr.isEmpty() ? null : new Rating(Integer.parseInt(ratingStr));

        System.out.print("Only available in-stock products? (y/n): ");
        boolean onlyAvailable = scanner.nextLine().trim().equalsIgnoreCase("y");

        ProductFilterCriteria criteria =
                new ProductFilterCriteria(
                        categoryId, minPrice, maxPrice, brand, minRating, onlyAvailable);

        System.out.println(
                "Sort options: 1=CHEAPEST, 2=MOST_EXPENSIVE, 3=NEWEST, 4=MOST_POPULAR, 5=HIGHEST_RATED");
        System.out.print("Choose sort option (or leave blank): ");
        String sortChoice = scanner.nextLine().trim();
        ProductSortOption sortOption =
                switch (sortChoice) {
                    case "1" -> ProductSortOption.CHEAPEST;
                    case "2" -> ProductSortOption.MOST_EXPENSIVE;
                    case "3" -> ProductSortOption.NEWEST;
                    case "4" -> ProductSortOption.MOST_POPULAR;
                    case "5" -> ProductSortOption.HIGHEST_RATED;
                    case "" -> null;
                    default -> throw new IllegalArgumentException("Invalid sort option (US12).");
                };

        List<Product> results = catalogService.filterAndSortProducts(criteria, sortOption);
        printProducts(results);
    }

    private void handleCategoriesFlow() {
        List<Category> categories = catalogService.listActiveCategories();
        if (categories.isEmpty()) {
            System.out.println("No active categories found.");
            return;
        }
        System.out.println("--- Active Categories (US13) ---");
        for (Category category : categories) {
            System.out.println(category);
        }
        System.out.print("Enter Category UUID to view its products (or leave blank): ");
        String catStr = scanner.nextLine().trim();
        if (!catStr.isEmpty()) {
            List<Product> products =
                    catalogService.getProductsByCategory(UUID.fromString(catStr));
            if (products.isEmpty()) {
                System.out.println("No active products exist in this category (US14).");
            } else {
                printProducts(products);
            }
        }
    }

    private void handleSubmitReview(UUID userId) {
        System.out.print("Enter Product UUID to review: ");
        UUID productId = UUID.fromString(scanner.nextLine().trim());
        System.out.print("Enter Rating (1 to 5): ");
        int score = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Enter Review Comment: ");
        String comment = scanner.nextLine();

        Review review = reviewService.submitReview(userId, productId, score, comment);
        System.out.println("Review submitted successfully: " + review.getPublicView());
    }
}
