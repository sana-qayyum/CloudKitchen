package com.cloudkitchen.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generates readable unique IDs for orders, tickets, payments, items, brands, and riders.
 */
public final class IdGenerator {
    private static final AtomicInteger ORDER_SEQ = new AtomicInteger(1000);
    private static final AtomicInteger TICKET_SEQ = new AtomicInteger(2000);
    private static final AtomicInteger PAYMENT_SEQ = new AtomicInteger(3000);
    private static final AtomicInteger ITEM_SEQ = new AtomicInteger(100);
    private static final AtomicInteger BRAND_SEQ = new AtomicInteger(10);
    private static final AtomicInteger RIDER_SEQ = new AtomicInteger(10);

    private IdGenerator() {
    }

    public static void syncOrderSequence(int maxExisting) {
        if (maxExisting >= ORDER_SEQ.get()) {
            ORDER_SEQ.set(maxExisting);
        }
    }

    public static void syncItemSequence(int maxExisting) {
        if (maxExisting >= ITEM_SEQ.get()) {
            ITEM_SEQ.set(maxExisting);
        }
    }

    public static void syncBrandSequence(int maxExisting) {
        if (maxExisting >= BRAND_SEQ.get()) {
            BRAND_SEQ.set(maxExisting);
        }
    }

    public static void syncRiderSequence(int maxExisting) {
        if (maxExisting >= RIDER_SEQ.get()) {
            RIDER_SEQ.set(maxExisting);
        }
    }

    public static String nextOrderId() {
        return "ORD-" + ORDER_SEQ.incrementAndGet();
    }

    public static String nextTicketId() {
        return "KT-" + TICKET_SEQ.incrementAndGet();
    }

    public static String nextPaymentId() {
        return "PAY-" + PAYMENT_SEQ.incrementAndGet();
    }

    public static String nextItemId() {
        return "ITEM-" + ITEM_SEQ.incrementAndGet();
    }

    public static String nextBrandId() {
        return "BRD-" + BRAND_SEQ.incrementAndGet();
    }

    public static String nextRiderId() {
        return "RDR-" + RIDER_SEQ.incrementAndGet();
    }

    public static int extractNumericSuffix(String id) {
        if (id == null) {
            return 0;
        }
        int dash = id.lastIndexOf('-');
        if (dash < 0 || dash == id.length() - 1) {
            return 0;
        }
        try {
            return Integer.parseInt(id.substring(dash + 1));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
