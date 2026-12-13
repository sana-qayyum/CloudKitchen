# OOP Pillars & Design Patterns Documentation

## 1. The Four OOP Pillars in This Project

### A. Encapsulation
- **Where:** `Order`, `Cart`, `MenuItem`, `User`, `DeliveryPartner`
- **How:** All fields are `private` (e.g., `Order.totalAmount`, `Order.status`, `MenuItem.price`).
- **Protection:** `Order.getItems()` and `Order.getStatusHistory()` return `Collections.unmodifiableList(...)` so callers cannot mutate internal lists. `Order.transitionStatus(...)` validates transitions through `OrderStatus.canTransitionTo(...)`, and `InputValidator` rejects blank strings or negative prices before state changes.

### B. Inheritance
- **Menu Hierarchy:** `MenuItem` (abstract parent) -> `FoodItem`, `Beverage`, `Deal`.
  - Common attributes (`id`, `brandId`, `name`, `description`, `price`, `available`) live in `MenuItem`.
  - Subclasses add specialized fields: `vegetarian`/`spiceLevel` (`FoodItem`), `size`/`chilled` (`Beverage`), `includedItems`/`discountPercentage` (`Deal`).
- **User Hierarchy:** `User` (abstract parent) -> `Customer`, `KitchenStaff`, `DeliveryPartner`.
  - Common identity fields (`id`, `name`, `phone`) live in `User`, while each role adds role-specific fields (`deliveryAddress`, `station`, `vehicleType`/`distanceFromKitchenKm`/`activeOrdersCount`).

### C. Polymorphism
- **Runtime Polymorphism:** `MenuService.getMenuByBrand(...)` returns `List<MenuItem>`, where each element can be a `FoodItem`, `Beverage`, or `Deal`. Calling `item.getCategory()`, `item.getPreparationMinutes()`, and `item.getDisplayDetails()` dynamically dispatches to the subclass implementation.
- Similarly, `DeliveryFeeStrategy.calculateFee(...)` and `PaymentProcessor.processPayment(...)` execute different behaviors through a single interface reference.

### D. Abstraction
- **Abstract Classes:** `MenuItem` and `User` define shared state and abstract contracts (`getCategory()`, `getDisplayDetails()`, `getRole()`) that cannot be instantiated directly.
- **Interfaces:**
  - `PaymentProcessor`: hides gateway-specific payment details behind one `processPayment()` contract.
  - `MenuService`: allows `MenuServiceProxy` and `RealMenuService` to be used interchangeably by the UI.
  - `DeliveryFeeStrategy`: decouples fee calculation algorithms from `OrderFacade`.
  - `RiderAssignmentStrategy`: decouples rider selection logic from `RiderService`.

---

## 2. Mandatory Design Patterns

### 1. Facade Pattern
- **Problem Solved:** Placing an order requires coordinating 6+ subsystems (cart validation, delivery fee calculation, payment processing, kitchen ticket creation, rider assignment, and persistence). Letting the Swing GUI call all of them directly would tightly couple UI to business logic.
- **Classes Involved:** `OrderFacade`, `CartService`, `BrandService`, `OrderService`, `KitchenService`, `RiderService`.
- **How It Works:** `CustomerPanel` calls a single method `orderFacade.placeOrder(...)`, which executes all 8 steps in order and returns the confirmed `Order`.
- **Practical Example:** When the user clicks **Place Order**, `OrderFacade` validates the cart, computes the fee, charges the simulated card/wallet, creates `KT-2001`, assigns `Ali Raza`, saves `ORD-1001`, and clears the cart.

### 2. Strategy Pattern
- **Problem Solved:** Delivery fees and rider assignment rules change dynamically (flat rate vs. distance-based vs. peak-hour surge; nearest rider vs. least busy rider). Hardcoding `if/else` chains inside `OrderFacade` or `RiderService` violates the Open/Closed Principle.
- **Classes Involved:**
  - `DeliveryFeeStrategy` -> `FlatDeliveryFeeStrategy`, `DistanceBasedDeliveryFeeStrategy`, `PeakHourDeliveryFeeStrategy`.
  - `RiderAssignmentStrategy` -> `NearestRiderStrategy`, `LeastBusyRiderStrategy`.
- **How It Works:** The user selects a strategy from the Swing dropdown at runtime, and the selected strategy object is passed directly to `OrderFacade.placeOrder(...)` or `RiderService.setAssignmentStrategy(...)`.

### 3. Adapter Pattern
- **Problem Solved:** External payment gateways (`MockCardGateway.chargeCreditCard(cardNumber, totalDollars)` and `MockDigitalWalletGateway.executeWalletTransfer(walletId, value)`) have incompatible method names and return types (`boolean` vs `String`).
- **Classes Involved:** `PaymentProcessor`, `CardPaymentAdapter`, `WalletPaymentAdapter`, `MockCardGateway`, `MockDigitalWalletGateway`.
- **How It Works:** Each adapter implements `PaymentProcessor` and translates `processPayment(amount, accountReference)` into the underlying gateway's specific call, returning a uniform `PaymentResult`.

### 4. Proxy Pattern
- **Problem Solved:** Repeatedly reading menu items from disk/repository when customers browse brands is unnecessary I/O.
- **Classes Involved:** `MenuService`, `RealMenuService`, `MenuServiceProxy`.
- **How It Works:** `MenuServiceProxy` maintains an in-memory `Map<String, List<MenuItem>>` keyed by `brandId`.
  - First `getMenuByBrand(brandId)` -> **CACHE MISS** (fetches from `RealMenuService` and caches it).
  - Second `getMenuByBrand(brandId)` -> **CACHE HIT** (returns cached copy immediately).
  - `addMenuItem` / `updateMenuItem` / `removeMenuItem` -> **CACHE INVALIDATED** for that brand so stale prices/items are never served.
