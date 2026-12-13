package com.cloudkitchen.service;

import com.cloudkitchen.exception.ResourceNotFoundException;
import com.cloudkitchen.model.VirtualBrand;
import com.cloudkitchen.repository.BrandRepository;
import com.cloudkitchen.util.IdGenerator;
import java.util.List;

/**
 * Manages virtual food brands operating inside the cloud kitchen.
 */
public class BrandService {
    private final BrandRepository brandRepository;

    public BrandService(BrandRepository brandRepository) {
        this.brandRepository = brandRepository;
    }

    public List<VirtualBrand> getAllBrands() {
        return brandRepository.findAll();
    }

    public List<VirtualBrand> getActiveBrands() {
        return brandRepository.findAll().stream()
                .filter(VirtualBrand::isActive)
                .toList();
    }

    public VirtualBrand getBrandById(String brandId) {
        return brandRepository.findById(brandId)
                .orElseThrow(() -> new ResourceNotFoundException("Virtual brand not found: " + brandId));
    }

    public VirtualBrand createBrand(String name, String cuisine, String description) {
        VirtualBrand brand = new VirtualBrand(IdGenerator.nextBrandId(), name, cuisine, description);
        brandRepository.save(brand);
        return brand;
    }

    public void updateBrand(VirtualBrand brand) {
        brandRepository.save(brand);
    }
}
