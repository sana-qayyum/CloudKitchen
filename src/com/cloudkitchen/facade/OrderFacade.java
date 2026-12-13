package com.cloudkitchen.facade;

import com.cloudkitchen.adapter.PaymentProcessor;
import com.cloudkitchen.exception.PaymentFailedException;
import com.cloudkitchen.model.Cart;
import com.cloudkitchen.model.CartItem;
import com.cloudkitchen.model.DeliveryPartner;
import com.cloudkitchen.model.Order;
import com.cloudkitchen.model.OrderItem;
import com.cloudkitchen.model.PaymentResult;
import com.cloudkitchen.model.VirtualBrand;
import com.cloudkitchen.service.BrandService;
import com.cloudkitchen.service.CartService;
import com.cloudkitchen.service.KitchenService;
import com.cloudkitchen.service.OrderService;
import com.cloudkitchen.service.RiderService;
import com.cloudkitchen.strategy.DeliveryFeeStrategy;
import com.cloudkitchen.util.IdGenerator;
import com.cloudkitchen.util.InputValidator;
import java.util.ArrayList;
import java.util.List;

/**
 * Facade Pattern: Simplifies the multi-step order placement workflow behind a single method.
 * Coordinates CartService, DeliveryFeeStrategy, PaymentProcessor, KitchenService,
 * RiderService, and OrderService.
 */
public class OrderFacade {
    private final BrandService brandService;
    private final CartService cartService;
    private final OrderService orderService;
    private final KitchenService kitchenService;
    private final RiderService riderService;

    public OrderFacade(BrandService brandService, CartService cartService,
                       OrderService orderService, KitchenService kitchenService,
                       RiderService riderService) {
        this.brandService = brandService;
        this.cartService = cartService;
        this.orderService = orderService;
        this.kitchenService = kitchenService;
        this.riderService = riderService;
    }

    /**
     * Executes the complete 8-step order placement pipeline.
     */
    public Order placeOrder(String customerName, String deliveryAddress, double distanceKm,
                            DeliveryFeeStrategy deliveryFeeStrategy,
                            PaymentProcessor paymentProcessor, String paymentAccountRef) {
        // 1. Validate cart & inputs
        cartService.validateForCheckout();
        String validCustomer = InputValidator.requireNonBlank(customerName, "Customer name");
        String validAddress = InputValidator.requireNonBlank(deliveryAddress, "Delivery address");
        double validDistance = InputValidator.requireNonNegative(distanceKm, "Delivery distance");
        if (deliveryFeeStrategy == null) {
            throw new IllegalArgumentException("Delivery fee strategy must be selected.");
        }
        if (paymentProcessor == null) {
            throw new IllegalArgumentException("Payment method must be selected.");
        }

        Cart cart = cartService.getCart();
        VirtualBrand brand = brandService.getBrandById(cart.getBrandId());

        // 2. Calculate delivery fee
        double subtotal = cart.getSubtotal();
        double deliveryFee = deliveryFeeStrategy.calculateFee(subtotal, validDistance);

        // 3. Calculate final total
        double finalTotal = Math.round((subtotal + deliveryFee) * 100.0) / 100.0;

        // 4. Process payment
        PaymentResult paymentResult = paymentProcessor.processPayment(finalTotal, paymentAccountRef);
        if (!paymentResult.isSuccess()) {
            throw new PaymentFailedException(paymentResult.getMessage());
        }

        // Convert cart items into immutable order items
        List<OrderItem> orderItems = new ArrayList<>();
        int maxPrepMinutes = 10;
        for (CartItem ci : cart.getItems()) {
            orderItems.add(new OrderItem(
                    ci.getMenuItem().getId(),
                    ci.getMenuItem().getName(),
                    ci.getMenuItem().getCategory(),
                    ci.getMenuItem().getPrice(),
                    ci.getQuantity()
            ));
            maxPrepMinutes = Math.max(maxPrepMinutes, ci.getMenuItem().getPreparationMinutes());
        }

        Order order = new Order(
                IdGenerator.nextOrderId(),
                brand.getId(),
                brand.getName(),
                validCustomer,
                validAddress,
                validDistance,
                orderItems,
                subtotal,
                deliveryFee,
                deliveryFeeStrategy.getStrategyName(),
                paymentResult.getPaymentMethod(),
                paymentResult.getTransactionId()
        );

        // 5. Create kitchen ticket
        kitchenService.createTicket(order, maxPrepMinutes);

        // 6. Assign delivery rider
        DeliveryPartner assignedRider = riderService.assignRiderToOrder(order);
        if (assignedRider == null) {
            throw new IllegalStateException("Rider assignment failed.");
        }

        // 7. Save order
        orderService.saveOrder(order);

        // Clear cart after successful order placement
        cartService.clearCart();

        // 8. Return order confirmation
        return order;
    }
}
