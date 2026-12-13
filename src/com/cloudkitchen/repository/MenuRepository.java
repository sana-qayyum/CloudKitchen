package com.cloudkitchen.repository;

import com.cloudkitchen.model.MenuItem;
import com.cloudkitchen.util.IdGenerator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * File-backed repository for managing polymorphic MenuItem records.
 */
public class MenuRepository {
    private final String filePath;
    private final List<MenuItem> items;

    public MenuRepository(String dataDir) {
        this.filePath = dataDir + "/menu_items.dat";
        this.items = FileStorageHelper.loadList(filePath);
        for (MenuItem item : items) {
            IdGenerator.syncItemSequence(IdGenerator.extractNumericSuffix(item.getId()));
        }
    }

    public List<MenuItem> findAll() {
        return new ArrayList<>(items);
    }

    public List<MenuItem> findByBrandId(String brandId) {
        List<MenuItem> result = new ArrayList<>();
        for (MenuItem item : items) {
            if (item.getBrandId().equals(brandId)) {
                result.add(item);
            }
        }
        return result;
    }

    public Optional<MenuItem> findById(String itemId) {
        return items.stream().filter(i -> i.getId().equals(itemId)).findFirst();
    }

    public void save(MenuItem item) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equals(item.getId())) {
                items.set(i, item);
                persist();
                return;
            }
        }
        items.add(item);
        persist();
    }

    public boolean deleteById(String itemId) {
        boolean removed = items.removeIf(i -> i.getId().equals(itemId));
        if (removed) {
            persist();
        }
        return removed;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void persist() {
        FileStorageHelper.saveList(filePath, items);
    }
}
