# قراردادهای دسترسی به داده‌ها

هر واسط در بستهٔ repository یک پیاده‌سازی با پیشوند Memory در زیرپوشهٔ memory دارد. برای هر متد، امضا ورودی و نوع خروجی را مشخص می‌کند. در صورت شکست خواندن یا نوشتن، DataAccessException به فراخواننده می‌رسد. نبود داده، تأیید نشدن پرداخت و خطای دسترسی سه نتیجهٔ متفاوت‌اند.

خروجی جمعی عضویت در لحظهٔ خواندن را نمایش می‌دهد. خود موجودیت‌ها مانند فاز دوم در حافظه مشترک‌اند. ثبت تغییر با save، ثبت رویداد با append و حذف توکن با remove انجام می‌شود.

## [UserRepository](../../src/main/java/org/example/repository/UserRepository.java)

| امضا | کاربرد | نتیجهٔ موفق | نبود داده | شکست عملیات |
|---|---|---|---|---|
| `Optional<User> findById(UUID id)` | US3–7, US15–31, US33–36 | Look up the user with this id. | Optional.empty() | `DataAccessException` |
| `Optional<User> findByIdentifier(String identifier)` | US2, US4 | Find a trimmed email (case-insensitive) or exact phone number. | Optional.empty() | `DataAccessException` |
| `Optional<User> findConflict(Email email, PhoneNumber phone, UUID excludedId)` | US1, US6 | Find the first other account matching either non-null field. Null ID excludes nobody. | Optional.empty() | `DataAccessException` |
| `void save(User value)` | US1, US4–7 and bootstrap | Store the supplied user by id so subsequent reads see it. | کاربرد ندارد | `DataAccessException` |

## [SessionRepository](../../src/main/java/org/example/repository/SessionRepository.java)

| امضا | کاربرد | نتیجهٔ موفق | نبود داده | شکست عملیات |
|---|---|---|---|---|
| `Optional<Session> find(String token)` | US2–3 | Read the session for the supplied token, even if expired. | Optional.empty() | `DataAccessException` |
| `void save(Session value)` | US2 | Store the supplied session by token so subsequent reads see it. | کاربرد ندارد | `DataAccessException` |
| `void remove(String token)` | US3 | Forget the supplied token. Repeated removal leaves it absent. | کاربرد ندارد | `DataAccessException` |

## [RecoveryRepository](../../src/main/java/org/example/repository/RecoveryRepository.java)

| امضا | کاربرد | نتیجهٔ موفق | نبود داده | شکست عملیات |
|---|---|---|---|---|
| `Optional<UUID> ownerOf(String code)` | US4 | Find the account ID associated with a trimmed recovery code. | Optional.empty() | `DataAccessException` |
| `void issue(String code, UUID userId)` | US4 | Associate the generated code with this user ID. | کاربرد ندارد | `DataAccessException` |
| `void remove(String code)` | US4 | Remove this code after reset. Removing an absent code is harmless. | کاربرد ندارد | `DataAccessException` |

## [CategoryRepository](../../src/main/java/org/example/repository/CategoryRepository.java)

| امضا | کاربرد | نتیجهٔ موفق | نبود داده | شکست عملیات |
|---|---|---|---|---|
| `Optional<Category> findById(UUID id)` | US8–14, US33–34 | Look up the category with this id. | Optional.empty() | `DataAccessException` |
| `List<Category> active()` | US13 | Return every currently active category without any input. | [] | `DataAccessException` |
| `void save(Category value)` | Category creation and bootstrap | Store the supplied category by id so subsequent reads see it. | کاربرد ندارد | `DataAccessException` |

## [ProductRepository](../../src/main/java/org/example/repository/ProductRepository.java)

| امضا | کاربرد | نتیجهٔ موفق | نبود داده | شکست عملیات |
|---|---|---|---|---|
| `Optional<Product> findById(UUID id)` | US9, US15, US17, US20–25, US29–35 | Look up the product with this id. | Optional.empty() | `DataAccessException` |
| `List<Product> matching(String keyword, ProductFilterCriteria criteria, ProductSortOption sort)` | US8, US10–12 | Match a normalized keyword, filter and order. A null argument omits that restriction. | [] | `DataAccessException` |
| `List<Product> inCategory(UUID categoryId)` | US14, US28, admin catalog | Return products in this category, or all products when categoryId is null. | [] | `DataAccessException` |
| `List<Product> lowStock(int threshold)` | US28 | Return products whose stock is at or below the supplied threshold. | [] | `DataAccessException` |
| `void save(Product value)` | US23, US25, US29–31, US33–35 | Store the supplied product by id so subsequent reads see it. | کاربرد ندارد | `DataAccessException` |

## [CartRepository](../../src/main/java/org/example/repository/CartRepository.java)

| امضا | کاربرد | نتیجهٔ موفق | نبود داده | شکست عملیات |
|---|---|---|---|---|
| `Optional<Cart> findByOwner(UUID ownerId)` | US15–22 | Look up this owner’s cart without creating it. | Optional.empty() | `DataAccessException` |
| `void save(Cart value)` | US15–22 | Store the supplied cart by owner ID so subsequent reads see it. | کاربرد ندارد | `DataAccessException` |

## [OrderRepository](../../src/main/java/org/example/repository/OrderRepository.java)

| امضا | کاربرد | نتیجهٔ موفق | نبود داده | شکست عملیات |
|---|---|---|---|---|
| `Optional<Order> findById(UUID id)` | US23–25, US27 | Look up the order with this id. | Optional.empty() | `DataAccessException` |
| `List<Order> byOwner(UUID ownerId)` | US26 | Return orders owned by the supplied user ID. | [] | `DataAccessException` |
| `List<Order> byStatus(OrderStatus status)` | US36 | Return orders matching the supplied status. Null selects all. | [] | `DataAccessException` |
| `boolean containsProduct(UUID ownerId, UUID productId, Set<OrderStatus> statuses)` | US30–31 | Test whether an order for this owner and product has one of the supplied states. | false | `DataAccessException` |
| `void save(Order value)` | US20–25 | Store the supplied order by id so subsequent reads see it. | کاربرد ندارد | `DataAccessException` |

## [PaymentRepository](../../src/main/java/org/example/repository/PaymentRepository.java)

| امضا | کاربرد | نتیجهٔ موفق | نبود داده | شکست عملیات |
|---|---|---|---|---|
| `void save(Payment value)` | US23–25 | Store the supplied payment by id so subsequent reads see it. | کاربرد ندارد | `DataAccessException` |

## [ReviewRepository](../../src/main/java/org/example/repository/ReviewRepository.java)

| امضا | کاربرد | نتیجهٔ موفق | نبود داده | شکست عملیات |
|---|---|---|---|---|
| `void append(Review review)` | US30–31 | Append the supplied review to the associated product history. | کاربرد ندارد | `DataAccessException` |
| `List<Review> approvedFor(UUID productId)` | US30–32 | Return only approved reviews of this product in submission order. | [] | `DataAccessException` |

## [StockLogRepository](../../src/main/java/org/example/repository/StockLogRepository.java)

| امضا | کاربرد | نتیجهٔ موفق | نبود داده | شکست عملیات |
|---|---|---|---|---|
| `void append(String entry)` | US29 | Append this formatted adjustment record to the end of the log. | کاربرد ندارد | `DataAccessException` |
| `List<String> entries()` | US29 | Read the complete history, oldest first. No input is required. | [] | `DataAccessException` |

## [TransactionRepository](../../src/main/java/org/example/repository/TransactionRepository.java)

| امضا | کاربرد | نتیجهٔ موفق | نبود داده | شکست عملیات |
|---|---|---|---|---|
| `void record(String reference, Money amount)` | US23, US25 | Remember the amount charged under this gateway reference. | کاربرد ندارد | `DataAccessException` |
| `Optional<Money> amountFor(String reference)` | US25 | Look up the amount for this reference without charging again. | Optional.empty() | `DataAccessException` |
