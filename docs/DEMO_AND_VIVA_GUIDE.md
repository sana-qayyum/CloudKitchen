# Demo Guide & Viva Preparation

## 1. Step-by-Step Live Demo Guide

1. **Launch the App:** Run `Main.java` to open the Swing Desktop GUI. Notice the **Dashboard** tab shows 2 seeded virtual brands (`Urban Burger Lab` and `Spice Route Kitchen`), 3 riders, and order KPIs.
2. **Demonstrate Menu Caching (Proxy Pattern):**
   - Go to the **Customer** tab. Notice the top-right badge shows `Proxy: CACHE MISS for brand BRD-11 -> Loaded from repository`.
   - Click **Load Menu** again for the same brand -> the badge updates to `Proxy: CACHE HIT for brand BRD-11`.
3. **Browse Multiple Virtual Brands & Polymorphic Menu Items:**
   - Switch between `Urban Burger Lab` and `Spice Route Kitchen` in the Brand dropdown.
   - Point out `Food`, `Beverage`, and `Deal` rows in the menu table, each displaying subtype-specific details via `getDisplayDetails()`.
4. **Shopping Cart & Delivery Fee Strategies:**
   - Select items and click **Add to Cart**.
   - Change **Delivery Strategy** between `Flat Delivery Fee ($3.00)`, `Distance-Based ($1.50 + $0.80/km)`, and `Peak-Hour Surge (1.5x)` to show live delivery fee and total updates.
5. **Simulated Payment Adapters (Success & Failure):**
   - Enter `0000111122223333` with `Card Payment` and click **Place Order** -> shows simulated decline error.
   - Switch to `Digital Wallet`, enter `ali_wallet_01`, and click **Place Order** -> succeeds and shows Order ID, Kitchen Ticket ID, and Assigned Rider.
6. **Complete Order Lifecycle (Kitchen & Rider):**
   - Open **Kitchen Staff** tab -> select the order -> click **Accept Order** (`PLACED -> PREPARING`) -> click **Mark Order Ready** (`PREPARING -> READY`).
   - Open **Delivery Partner** tab -> select the order -> click **Mark Picked Up** (`READY -> PICKED_UP`) -> click **Mark Delivered** (`PICKED_UP -> DELIVERED`).
7. **Cache Invalidation & Admin:**
   - Open **Admin / Brand Manager** -> **Manage Menu Items** -> update a price -> return to **Customer** tab and load that brand again -> **CACHE MISS** reloads the updated price.
8. **Order History Persistence:**
   - Close and restart the application. Open **Dashboard** or **Customer** -> previous orders and their final statuses remain loaded from `data/orders.dat`.

---

## 2. Viva Questions & Answers (22 Questions)

1. **What is a Cloud Kitchen?**
   A single physical kitchen facility that prepares food for multiple virtual restaurant brands exclusively for delivery, without dine-in seating.
2. **Why did you separate `ui` from `service` and `model`?**
   To keep business rules independent of Swing components. If we later switch to a web or mobile UI, all models, services, and patterns remain reusable without modification.
3. **How is Encapsulation enforced in `Order`?**
   Fields are `private`, `getItems()` returns an unmodifiable list, `totalAmount` has no public setter, and `status` can only change via `transitionStatus()` after validation.
4. **Why is `MenuItem` an abstract class instead of an interface?**
   Because `FoodItem`, `Beverage`, and `Deal` share common state (`id`, `brandId`, `name`, `description`, `price`, `available`) and getters/setters, which an abstract class can hold while still requiring subclasses to implement `getCategory()`, `getPreparationMinutes()`, and `getDisplayDetails()`.
5. **Give an example of Runtime Polymorphism in your project.**
   `List<MenuItem>` holds `FoodItem`, `Beverage`, and `Deal` objects. When `CustomerPanel` populates the table using `m.getCategory()` and `m.getDisplayDetails()`, the JVM resolves the overridden method at runtime.
6. **Why did you use `User` as a base class?**
   `Customer`, `KitchenStaff`, and `DeliveryPartner` share `id`, `name`, and `phone`, while each overrides `getRole()` polymorphically.
7. **What problem does `OrderFacade` solve?**
   It hides the 8-step checkout workflow (cart check, fee calculation, payment, kitchen ticket, rider assignment, saving, clearing cart) behind a single `placeOrder()` call.
8. **What happens in `OrderFacade` if payment fails?**
   `PaymentProcessor.processPayment()` returns `success = false`, `OrderFacade` throws `PaymentFailedException`, no kitchen ticket or rider is assigned, and the cart stays intact so the user can retry.
9. **How does the Strategy Pattern work for delivery fees?**
   `DeliveryFeeStrategy` defines `calculateFee(subtotal, distanceKm)`. Three concrete classes (`FlatDeliveryFeeStrategy`, `DistanceBasedDeliveryFeeStrategy`, `PeakHourDeliveryFeeStrategy`) implement it and can be swapped at runtime without changing `OrderFacade`.
10. **Where else is the Strategy Pattern used?**
    In rider assignment via `RiderAssignmentStrategy` with `NearestRiderStrategy` and `LeastBusyRiderStrategy`.
11. **Why did you use the Adapter Pattern for payments?**
    `MockCardGateway` uses `chargeCreditCard(cardNumber, totalDollars)` returning `boolean`, while `MockDigitalWalletGateway` uses `executeWalletTransfer(walletId, value)` returning `String`. `CardPaymentAdapter` and `WalletPaymentAdapter` convert both into `PaymentProcessor.processPayment()`.
12. **How does `MenuServiceProxy` demonstrate the Proxy Pattern?**
    It implements the same `MenuService` interface as `RealMenuService`, intercepts `getMenuByBrand()`, caches results in a `HashMap`, logs `CACHE HIT` / `CACHE MISS`, and invalidates the cache on `addMenuItem()`, `updateMenuItem()`, or `removeMenuItem()`.
13. **How do you prevent invalid order status transitions?**
    `OrderStatus` defines `canTransitionTo(OrderStatus next)` using a `switch` expression. `Order.transitionStatus()` checks it and throws `InvalidOrderException` for illegal jumps like `PLACED -> DELIVERED`.
14. **Can an order be cancelled after it is `PICKED_UP` or `DELIVERED`?**
    No. `OrderStatus.canTransitionTo(CANCELLED)` only returns `true` for `PLACED` and `PREPARING`.
15. **How does rider workload stay accurate?**
    When `RiderService.assignRiderToOrder()` assigns a rider, `incrementActiveOrders()` is called. When `markDelivered()` completes, `decrementActiveOrders()` is called and persisted.
16. **Why did you choose Java Object Serialization for file handling?**
    It is built into standard Java, requires no external libraries, and preserves polymorphic `MenuItem` subclasses and nested `OrderItem` lists cleanly.
17. **How do you handle missing or corrupted data files?**
    `FileStorageHelper.loadList()` checks if the file exists and is non-empty, catches `IOException` / `ClassNotFoundException`, logs a warning, and returns an empty `ArrayList` safely.
18. **How do you avoid losing data if a write fails midway?**
    `FileStorageHelper.saveList()` writes to a `.tmp` file first and then atomically moves it over the target `.dat` file.
19. **How are unique IDs generated across restarts?**
    `IdGenerator` uses `AtomicInteger` sequences (`ORD-1001`, `KT-2001`, etc.), and repositories call `sync*Sequence(...)` when loading saved files so new IDs never collide with existing ones.
20. **Why shouldn't Swing GUI updates happen off the Event Dispatch Thread?**
    Swing components are not thread-safe, so `Main.java` launches `CloudKitchenFrame` inside `SwingUtilities.invokeLater(...)`.
21. **How do multiple tabs stay synchronized in the GUI?**
    `AppContext` maintains refresh listeners; whenever an order is placed, accepted, delivered, or a menu item is updated, `context.notifyDataChanged()` refreshes all panels.
22. **How can you verify all requirements without manually clicking every screen?**
    By running `com.cloudkitchen.TestRunner`, which executes 25 automated checks covering validation, OOP, patterns, lifecycle transitions, and file persistence reload.
