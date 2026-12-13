package com.cloudkitchen.proxy;

import com.cloudkitchen.model.MenuItem;
import java.util.List;

/**
 * Service abstraction for menu retrieval and management.
 */
public interface MenuService {
    List<MenuItem> getMenuByBrand(String brandId);

    List<MenuItem> getAllMenuItems();

    MenuItem getMenuItemById(String itemId);

    void addMenuItem(MenuItem item);

    void updateMenuItem(MenuItem item);

    boolean removeMenuItem(String itemId);

    String getLastCacheStatus();
}
