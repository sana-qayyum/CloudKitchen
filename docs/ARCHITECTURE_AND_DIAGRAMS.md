# Cloud Kitchen Food Delivery System — Architecture, Diagrams & Persistence

## 1. Use Case Diagram

Actors:
- **Customer**
- **Kitchen Staff**
- **Delivery Partner**
- **Brand Manager / Admin**
- **External Payment Gateway (Simulated)**

```mermaid
flowchart LR
    Customer(["Customer"])
    Kitchen(["Kitchen Staff"])
    Rider(["Delivery Partner"])
    Admin(["Brand Manager / Admin"])
    Gateway(["External Payment Gateway (Simulated)"])

    UC1(["UC1: Browse Virtual Brands & Menu"])
    UC2(["UC2: Manage Shopping Cart"])
    UC3(["UC3: Select Delivery Fee Strategy"])
    UC4(["UC4: Place Order & Checkout"])
    UC5(["UC5: Process Simulated Payment"])
    UC6(["UC6: Track Order & View History"])
    UC7(["UC7: Accept & Prepare Order"])
    UC8(["UC8: Mark Order Ready"])
    UC9(["UC9: Pick Up & Deliver Order"])
    UC10(["UC10: Manage Brands, Menu & Riders"])

    Customer --> UC1
    Customer --> UC2
    Customer --> UC3
    Customer --> UC4
    Customer --> UC6
    UC4 --> UC5
    UC5 --> Gateway

    Kitchen --> UC7
    Kitchen --> UC8

    Rider --> UC9

    Admin --> UC10
    Admin --> UC1
```

---

## 2. Sequence Diagram: Complete Order Placement (`OrderFacade.placeOrder`)

```mermaid
sequenceDiagram
    actor Customer
    participant UI as CustomerPanel (Swing)
    participant Facade as OrderFacade
    participant Cart as CartService
    participant Fee as DeliveryFeeStrategy
    participant Pay as PaymentProcessor (Adapter)
    participant Kitchen as KitchenService
    participant Rider as RiderService
    participant Repo as OrderService / OrderRepository

    Customer->>UI: Click "Place Order"
    UI->>Facade: placeOrder(name, addr, dist, feeStrategy, paymentAdapter, ref)
    Facade->>Cart: validateForCheckout()
    Cart-->>Facade: Valid (non-empty cart)
    Facade->>Fee: calculateFee(subtotal, distanceKm)
    Fee-->>Facade: deliveryFee
    Note over Facade: finalTotal = subtotal + deliveryFee
    Facade->>Pay: processPayment(finalTotal, ref)
    Pay-->>Facade: PaymentResult(success=true, txId)
    Facade->>Kitchen: createTicket(order, estMinutes)
    Kitchen-->>Facade: KitchenTicket (saved)
    Facade->>Rider: assignRiderToOrder(order)
    Rider-->>Facade: DeliveryPartner assigned
    Facade->>Repo: saveOrder(order)
    Repo-->>Facade: Order persisted to data/orders.dat
    Facade->>Cart: clearCart()
    Facade-->>UI: Order confirmation
    UI-->>Customer: Show Order ID, Ticket ID, Rider & Total
```

---

## 3. File Handling & Persistence Approach

All domain records are persisted locally in the `data/` directory using **Java Object Serialization** (`ObjectOutputStream` / `ObjectInputStream`) managed by `FileStorageHelper`:
- `data/brands.dat` — Virtual brands (`VirtualBrand`)
- `data/menu_items.dat` — Polymorphic menu items (`FoodItem`, `Beverage`, `Deal`)
- `data/riders.dat` — Delivery partners (`DeliveryPartner`)
- `data/orders.dat` — Orders and full status history (`Order`)
- `data/kitchen_tickets.dat` — Kitchen preparation tickets (`KitchenTicket`)

**Why Java Serialization?**
1. **Zero external dependencies:** Uses standard `java.io` classes built into JDK 21.
2. **Polymorphic graph preservation:** Automatically preserves `MenuItem` subclasses (`FoodItem`, `Beverage`, `Deal`), nested `OrderItem` lists, and `OrderStatus` history without writing custom string parsers.
3. **Crash-safe writes:** `FileStorageHelper.saveList` writes to a `.tmp` file first and atomically replaces the target file using `Files.move(..., StandardCopyOption.REPLACE_EXISTING)` so existing records are never corrupted on partial writes.
4. **Graceful recovery:** Missing, empty, or corrupted `.dat` files are caught safely and return an empty list instead of crashing the application.
