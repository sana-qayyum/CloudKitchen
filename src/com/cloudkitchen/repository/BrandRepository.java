package com.cloudkitchen.repository;

import com.cloudkitchen.model.VirtualBrand;
import com.cloudkitchen.util.IdGenerator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * File-backed repository for managing VirtualBrand records.
 */
public class BrandRepository {
    private final String filePath;
    private final List<VirtualBrand> brands;

    public BrandRepository(String dataDir) {
        this.filePath = dataDir + "/brands.dat";
        this.brands = FileStorageHelper.loadList(filePath);
        for (VirtualBrand b : brands) {
            IdGenerator.syncBrandSequence(IdGenerator.extractNumericSuffix(b.getId()));
        }
    }

    public List<VirtualBrand> findAll() {
        return new ArrayList<>(brands);
    }

    public Optional<VirtualBrand> findById(String brandId) {
        return brands.stream().filter(b -> b.getId().equals(brandId)).findFirst();
    }

    public void save(VirtualBrand brand) {
        for (int i = 0; i < brands.size(); i++) {
            if (brands.get(i).getId().equals(brand.getId())) {
                brands.set(i, brand);
                persist();
                return;
            }
        }
        brands.add(brand);
        persist();
    }

    public boolean isEmpty() {
        return brands.isEmpty();
    }

    public void persist() {
        FileStorageHelper.saveList(filePath, brands);
    }
}
