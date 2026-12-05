# Online Shop - Software Design Principles Project (Phase 1 - Part 2)

## Project Architecture & Layers
- `org.example.Main`: Entry point and in-memory dependency wiring
- `org.example.model.enums`: Domain enumerations (`UserRole`, `OrderStatus`, `PaymentStatus`, `ProductSortOption`)
- `org.example.model.valueobject`: Immutable self-validating Value Objects (`Money`, `Email`, `PhoneNumber`, `PasswordHash`, `Quantity`, `Rating`, `Address`, `CartItem`, `OrderItem`, `ProductFilterCriteria`)
- `org.example.model.entity`: Domain Entities & ADTs (`User`, `Session`, `Category`, `Product`, `Cart`, `Order`, `Payment`, `Review`)
- `org.example.service`: Application Services & Gateway Interface (`PaymentGateway`, `InMemoryPaymentGateway`, `AuthService`, `UserService`, `CatalogService`, `InventoryService`, `CartService`, `OrderService`, `PaymentService`, `ReviewService`)
- `org.example.cli`: Terminal User Interface (`MainMenuCli`, `AuthCli`, `ProfileCli`, `CatalogCli`, `CartCli`, `OrderCli`, `AdminCli`)

## How to Run
1. Open the `online-shop` folder in **IntelliJ IDEA** as a Maven project (JDK 17+).
2. Run `org.example.Main`.
3. Default seeded accounts:
   - **Admin:** `admin@shop.ir` / `admin123`
   - **Customer:** `ali@example.com` / `pass123`
