package com.cloudkitchen.repository;

import com.cloudkitchen.model.Order;
import com.cloudkitchen.util.IdGenerator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * File-backed repository for storing Orders and persistent Order History.
 */
public class OrderRepository {
    private final String filePath;
    private final List<Order> orders;

    public OrderRepository(String dataDir) {
        this.filePath = dataDir + "/orders.dat";
        this.orders = FileStorageHelper.loadList(filePath);
        for (Order o : orders) {
            IdGenerator.syncOrderSequence(IdGenerator.extractNumericSuffix(o.getOrderId()));
        }
    }

    public List<Order> findAll() {
        return new ArrayList<>(orders);
    }

    public Optional<Order> findById(String orderId) {
        return orders.stream().filter(o -> o.getOrderId().equals(orderId)).findFirst();
    }

    public void save(Order order) {
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getOrderId().equals(order.getOrderId())) {
                orders.set(i, order);
                persist();
                return;
            }
        }
        orders.add(order);
        persist();
    }

    public void persist() {
        FileStorageHelper.saveList(filePath, orders);
    }
}
