package com.cloudkitchen.proxy;

import com.cloudkitchen.exception.ResourceNotFoundException;
import com.cloudkitchen.model.MenuItem;
import com.cloudkitchen.repository.MenuRepository;
import java.util.List;

/**
 * Real subject that fetches and persists menu items directly via MenuRepository.
 */
public class RealMenuService implements MenuService {
    private final MenuRepository menuRepository;

    public RealMenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    @Override
    public List<MenuItem> getMenuByBrand(String brandId) {
        return menuRepository.findByBrandId(brandId);
    }

    @Override
    public List<MenuItem> getAllMenuItems() {
        return menuRepository.findAll();
    }

    @Override
    public MenuItem getMenuItemById(String itemId) {
        return menuRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found: " + itemId));
    }

    @Override
    public void addMenuItem(MenuItem item) {
        menuRepository.save(item);
    }

    @Override
    public void updateMenuItem(MenuItem item) {
        if (menuRepository.findById(item.getId()).isEmpty()) {
            throw new ResourceNotFoundException("Cannot update missing menu item: " + item.getId());
        }
        menuRepository.save(item);
    }

    @Override
    public boolean removeMenuItem(String itemId) {
        return menuRepository.deleteById(itemId);
    }

    @Override
    public String getLastCacheStatus() {
        return "DIRECT (No Cache)";
    }
}
