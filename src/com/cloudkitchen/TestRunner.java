package com.cloudkitchen;

import com.cloudkitchen.adapter.CardPaymentAdapter;
import com.cloudkitchen.adapter.PaymentProcessor;
import com.cloudkitchen.adapter.WalletPaymentAdapter;
import com.cloudkitchen.exception.InvalidOrderException;
import com.cloudkitchen.exception.PaymentFailedException;
import com.cloudkitchen.exception.ValidationException;
import com.cloudkitchen.model.Beverage;
import com.cloudkitchen.model.Customer;
import com.cloudkitchen.model.Deal;
import com.cloudkitchen.model.DeliveryPartner;
import com.cloudkitchen.model.FoodItem;
import com.cloudkitchen.model.KitchenStaff;
import com.cloudkitchen.model.MenuItem;
import com.cloudkitchen.model.Order;
import com.cloudkitchen.model.OrderStatus;
import com.cloudkitchen.model.PaymentResult;
import com.cloudkitchen.model.User;
import com.cloudkitchen.model.VirtualBrand;
import com.cloudkitchen.strategy.DeliveryFeeStrategy;
import com.cloudkitchen.strategy.DistanceBasedDeliveryFeeStrategy;
import com.cloudkitchen.strategy.FlatDeliveryFeeStrategy;
import com.cloudkitchen.strategy.LeastBusyRiderStrategy;
import com.cloudkitchen.strategy.NearestRiderStrategy;
import com.cloudkitchen.strategy.PeakHourDeliveryFeeStrategy;
import com.cloudkitchen.ui.AppContext;
import java.io.File;
import java.util.List;

/**
 * Automated verification runner testing all 11 mandatory functional, OOP, pattern, and persistence requirements.
 */
public class TestRunner {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        String testDir = "data_test_run";
        deleteDirectory(new File(testDir));

        try {
            testMenuItemValidation();
            testInheritanceAndPolymorphism();
            testCartCalculations();
            testDeliveryFeeStrategies();
            testPaymentAdapters();
            testRiderAssignmentStrategies();
            testProxyCaching(testDir);
            testFacadeOrderPlacementAndTotals(testDir);
            testOrderStatusTransitions(testDir);
            testFilePersistenceReload(testDir);
        } finally {
            deleteDirectory(new File(testDir));
        }

        System.out.println("\n========================================");
        System.out.println("TEST SUMMARY: Passed = " + passed + ", Failed = " + failed);
        System.out.println("========================================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testMenuItemValidation() {
        try {
            new FoodItem("ITEM-T1", "BRD-1", "", "Desc", 5.0, true, "Mild");
            fail("Expected ValidationException for blank item name");
        } catch (ValidationException e) {
            pass("MenuItem validation rejects blank name");
        }

        try {
            new Beverage("ITEM-T2", "BRD-1", "Cola", "Cold drink", -2.0, "330ml", true);
            fail("Expected ValidationException for negative price");
        } catch (ValidationException e) {
            pass("MenuItem validation rejects negative price");
        }
    }

    private static void testInheritanceAndPolymorphism() {
        MenuItem food = new FoodItem("I1", "B1", "Burger", "Beef", 8.0, false, "Mild");
        MenuItem drink = new Beverage("I2", "B1", "Shake", "Vanilla", 4.0, "350ml", true);
        MenuItem deal = new Deal("I3", "B1", "Combo", "Meal", 10.0, "Burger + Shake", 15);

        assertTrue("Food".equals(food.getCategory()) && food.getPreparationMinutes() == 15,
                "Polymorphic FoodItem behavior");
        assertTrue("Beverage".equals(drink.getCategory()) && drink.getPreparationMinutes() == 5,
                "Polymorphic Beverage behavior");
        assertTrue("Deal".equals(deal.getCategory()) && deal.getDisplayDetails().contains("15%"),
                "Polymorphic Deal behavior");

        User customer = new Customer("U1", "Sara", "0300", "Street 1");
        User staff = new KitchenStaff("U2", "Bilal", "0301", "Grill");
        User rider = new DeliveryPartner("U3", "Ali", "0302", "Bike", 1.0);
        assertTrue(customer.getRole().equals("Customer")
                        && staff.getRole().contains("Kitchen Staff")
                        && rider.getRole().contains("Delivery Partner"),
                "Polymorphic User hierarchy");
    }

    private static void testCartCalculations() {
        AppContext ctx = new AppContext("data_test_run");
        List<VirtualBrand> brands = ctx.getBrandService().getAllBrands();
        List<MenuItem> menu = ctx.getMenuService().getMenuByBrand(brands.get(0).getId());
        MenuItem first = menu.get(0);
        MenuItem second = menu.get(1);

        ctx.getCartService().addItem(first, 2);
        ctx.getCartService().addItem(second, 1);
        double expected = Math.round((first.getPrice() * 2 + second.getPrice()) * 100.0) / 100.0;
        assertTrue(Math.abs(ctx.getCartService().getCart().getSubtotal() - expected) < 0.01,
                "Cart subtotal calculation accurate");

        ctx.getCartService().updateQuantity(first.getId(), 3);
        double expectedUpdated = Math.round((first.getPrice() * 3 + second.getPrice()) * 100.0) / 100.0;
        assertTrue(Math.abs(ctx.getCartService().getCart().getSubtotal() - expectedUpdated) < 0.01,
                "Cart quantity update recalculates subtotal");

        ctx.getCartService().removeItem(second.getId());
        assertTrue(ctx.getCartService().getCart().getItems().size() == 1,
                "Cart item removal works");
        ctx.getCartService().clearCart();
    }

    private static void testDeliveryFeeStrategies() {
        DeliveryFeeStrategy flat = new FlatDeliveryFeeStrategy();
        DeliveryFeeStrategy dist = new DistanceBasedDeliveryFeeStrategy();
        DeliveryFeeStrategy peak = new PeakHourDeliveryFeeStrategy();

        assertTrue(flat.calculateFee(20.0, 5.0) == 3.00, "FlatDeliveryFeeStrategy = $3.00");
        assertTrue(dist.calculateFee(20.0, 5.0) == 5.50, "DistanceBasedDeliveryFeeStrategy (5km) = $5.50");
        assertTrue(peak.calculateFee(20.0, 5.0) == 11.25, "PeakHourDeliveryFeeStrategy (5km) = $11.25");
    }

    private static void testPaymentAdapters() {
        PaymentProcessor card = new CardPaymentAdapter();
        PaymentResult cardOk = card.processPayment(15.0, "4242111122223333");
        PaymentResult cardFail = card.processPayment(15.0, "0000111122223333");
        assertTrue(cardOk.isSuccess() && !cardFail.isSuccess(), "CardPaymentAdapter success & failure");

        PaymentProcessor wallet = new WalletPaymentAdapter();
        PaymentResult walletOk = wallet.processPayment(15.0, "wallet_ali_99");
        PaymentResult walletFail = wallet.processPayment(15.0, "FAIL_WALLET");
        assertTrue(walletOk.isSuccess() && !walletFail.isSuccess(), "WalletPaymentAdapter success & failure");
    }

    private static void testRiderAssignmentStrategies() {
        DeliveryPartner r1 = new DeliveryPartner("R1", "Farhan", "111", "Bike", 3.5);
        DeliveryPartner r2 = new DeliveryPartner("R2", "Zain", "222", "Bike", 1.1);
        r2.incrementActiveOrders();
        r2.incrementActiveOrders();
        DeliveryPartner r3 = new DeliveryPartner("R3", "Hamza", "333", "Scooter", 2.0);
        List<DeliveryPartner> list = List.of(r1, r2, r3);

        DeliveryPartner nearest = new NearestRiderStrategy().selectRider(list);
        DeliveryPartner leastBusy = new LeastBusyRiderStrategy().selectRider(list);
        assertTrue("R2".equals(nearest.getId()), "NearestRiderStrategy selects closest rider (R2)");
        assertTrue("R3".equals(leastBusy.getId()), "LeastBusyRiderStrategy selects least busy rider (R3)");
    }

    private static void testProxyCaching(String testDir) {
        AppContext ctx = new AppContext(testDir);
        String brandId = ctx.getBrandService().getAllBrands().get(0).getId();

        ctx.getMenuService().getMenuByBrand(brandId);
        assertTrue(ctx.getMenuService().getLastCacheStatus().startsWith("CACHE MISS"),
                "Proxy first request triggers CACHE MISS");

        ctx.getMenuService().getMenuByBrand(brandId);
        assertTrue(ctx.getMenuService().getLastCacheStatus().startsWith("CACHE HIT"),
                "Proxy second request triggers CACHE HIT");

        MenuItem item = ctx.getMenuService().getMenuByBrand(brandId).get(0);
        item.setPrice(item.getPrice() + 1.0);
        ctx.getMenuService().updateMenuItem(item);
        assertTrue(ctx.getMenuService().getLastCacheStatus().startsWith("CACHE INVALIDATED"),
                "Proxy invalidates cache on menu update");

        ctx.getMenuService().getMenuByBrand(brandId);
        assertTrue(ctx.getMenuService().getLastCacheStatus().startsWith("CACHE MISS"),
                "Proxy reloads after cache invalidation (CACHE MISS)");
    }

    private static void testFacadeOrderPlacementAndTotals(String testDir) {
        AppContext ctx = new AppContext(testDir);
        String brandId = ctx.getBrandService().getAllBrands().get(0).getId();
        MenuItem item = ctx.getMenuService().getMenuByBrand(brandId).get(0);

        ctx.getCartService().addItem(item, 2);
        try {
            ctx.getOrderFacade().placeOrder("Test User", "Addr 1", 3.0,
                    new FlatDeliveryFeeStrategy(), new CardPaymentAdapter(), "000012345678");
            fail("Expected PaymentFailedException for declined card");
        } catch (PaymentFailedException e) {
            pass("OrderFacade aborts cleanly on payment failure");
        }

        Order order = ctx.getOrderFacade().placeOrder("Test User", "Addr 1", 3.0,
                new FlatDeliveryFeeStrategy(), new CardPaymentAdapter(), "4111222233334444");
        double expectedTotal = Math.round((item.getPrice() * 2 + 3.00) * 100.0) / 100.0;
        assertTrue(order.getStatus() == OrderStatus.PLACED
                        && order.getKitchenTicketId() != null
                        && order.getAssignedRiderId() != null
                        && Math.abs(order.getTotalAmount() - expectedTotal) < 0.01
                        && ctx.getCartService().getCart().isEmpty(),
                "OrderFacade completes 8-step order placement & clears cart");
    }

    private static void testOrderStatusTransitions(String testDir) {
        AppContext ctx = new AppContext(testDir);
        Order order = ctx.getOrderService().getAllOrders().get(0);
        String id = order.getOrderId();

        try {
            ctx.getRiderService().markDelivered(id);
            fail("Expected InvalidOrderException for jumping PLACED -> DELIVERED");
        } catch (InvalidOrderException e) {
            pass("Invalid status transition blocked (PLACED -> DELIVERED)");
        }

        ctx.getKitchenService().acceptOrder(id);
        ctx.getKitchenService().markOrderReady(id);
        ctx.getRiderService().markPickedUp(id);
        ctx.getRiderService().markDelivered(id);
        Order updated = ctx.getOrderService().getOrderById(id);
        assertTrue(updated.getStatus() == OrderStatus.DELIVERED,
                "Full lifecycle PLACED -> PREPARING -> READY -> PICKED_UP -> DELIVERED succeeds");
    }

    private static void testFilePersistenceReload(String testDir) {
        AppContext reloaded = new AppContext(testDir);
        List<Order> orders = reloaded.getOrderService().getAllOrders();
        assertTrue(!orders.isEmpty() && orders.get(0).getStatus() == OrderStatus.DELIVERED,
                "File persistence reloads saved orders and statuses after restart");
    }

    private static void assertTrue(boolean condition, String name) {
        if (condition) {
            pass(name);
        } else {
            fail(name);
        }
    }

    private static void pass(String name) {
        passed++;
        System.out.println("[PASS] " + name);
    }

    private static void fail(String name) {
        failed++;
        System.err.println("[FAIL] " + name);
    }

    private static void deleteDirectory(File dir) {
        if (!dir.exists()) {
            return;
        }
        File[] children = dir.listFiles();
        if (children != null) {
            for (File child : children) {
                deleteDirectory(child);
            }
        }
        dir.delete();
    }
}
