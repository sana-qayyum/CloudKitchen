package com.cloudkitchen.proxy;

import com.cloudkitchen.model.MenuItem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Caching Proxy for MenuService.
 * Demonstrates the Proxy Pattern by caching per-brand menus and invalidating on updates.
 */
public class MenuServiceProxy implements MenuService {
    private final MenuService realMenuService;
    private final Map<String, List<MenuItem>> brandMenuCache = new HashMap<>();
    private String lastCacheStatus = "IDLE";

    public MenuServiceProxy(MenuService realMenuService) {
        this.realMenuService = realMenuService;
    }

    @Override
    public List<MenuItem> getMenuByBrand(String brandId) {
        if (brandMenuCache.containsKey(brandId)) {
            lastCacheStatus = "CACHE HIT for brand " + brandId;
            System.out.println("[Proxy] " + lastCacheStatus);
            return new ArrayList<>(brandMenuCache.get(brandId));
        }

        lastCacheStatus = "CACHE MISS for brand " + brandId + " -> Loaded from repository";
        System.out.println("[Proxy] " + lastCacheStatus);
        List<MenuItem> loaded = realMenuService.getMenuByBrand(brandId);
        brandMenuCache.put(brandId, new ArrayList<>(loaded));
        return loaded;
    }

    @Override
    public List<MenuItem> getAllMenuItems() {
        return realMenuService.getAllMenuItems();
    }

    @Override
    public MenuItem getMenuItemById(String itemId) {
        return realMenuService.getMenuItemById(itemId);
    }

    @Override
    public void addMenuItem(MenuItem item) {
        realMenuService.addMenuItem(item);
        invalidateBrand(item.getBrandId(), "Menu item added");
    }

    @Override
    public void updateMenuItem(MenuItem item) {
        realMenuService.updateMenuItem(item);
        invalidateBrand(item.getBrandId(), "Menu item updated");
    }

    @Override
    public boolean removeMenuItem(String itemId) {
        MenuItem existing = realMenuService.getMenuItemById(itemId);
        boolean removed = realMenuService.removeMenuItem(itemId);
        if (removed) {
            invalidateBrand(existing.getBrandId(), "Menu item removed");
        }
        return removed;
    }

    private void invalidateBrand(String brandId, String reason) {
        brandMenuCache.remove(brandId);
        lastCacheStatus = "CACHE INVALIDATED for brand " + brandId + " (" + reason + ")";
        System.out.println("[Proxy] " + lastCacheStatus);
    }

    public void clearCache() {
        brandMenuCache.clear();
        lastCacheStatus = "CACHE CLEARED";
        System.out.println("[Proxy] " + lastCacheStatus);
    }

    @Override
    public String getLastCacheStatus() {
        return lastCacheStatus;
    }
}
