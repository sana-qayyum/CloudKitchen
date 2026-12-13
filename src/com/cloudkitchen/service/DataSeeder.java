package com.cloudkitchen.service;

import com.cloudkitchen.model.Beverage;
import com.cloudkitchen.model.Deal;
import com.cloudkitchen.model.FoodItem;
import com.cloudkitchen.model.VirtualBrand;
import com.cloudkitchen.proxy.MenuService;
import com.cloudkitchen.repository.BrandRepository;
import com.cloudkitchen.repository.MenuRepository;
import com.cloudkitchen.repository.RiderRepository;

/**
 * Seeds initial virtual brands, polymorphic menu items, and delivery riders when storage is empty.
 */
public final class DataSeeder {
    private DataSeeder() {
    }

    public static void seedIfEmpty(BrandRepository brandRepo, MenuRepository menuRepo,
                                   MenuService menuService, RiderRepository riderRepo,
                                   BrandService brandService, RiderService riderService) {
        if (brandRepo.isEmpty()) {
            VirtualBrand urbanBurger = brandService.createBrand(
                    "Urban Burger Lab", "Gourmet Burgers", "Smash burgers, loaded fries, and craft shakes.");
            VirtualBrand spiceRoute = brandService.createBrand(
                    "Spice Route Kitchen", "South Asian Grill", "Charcoal kebabs, biryanis, and traditional drinks.");

            if (menuRepo.isEmpty()) {
                menuService.addMenuItem(new FoodItem("ITEM-101", urbanBurger.getId(),
                        "Double Smash Burger", "Two seared beef patties with cheddar and house sauce", 9.50, false, "Mild"));
                menuService.addMenuItem(new FoodItem("ITEM-102", urbanBurger.getId(),
                        "Crispy Veggie Burger", "Plant-based patty with avocado and herb mayo", 8.00, true, "Mild"));
                menuService.addMenuItem(new Beverage("ITEM-103", urbanBurger.getId(),
                        "Salted Caramel Shake", "Creamy hand-spun vanilla caramel milkshake", 4.25, "400ml", true));
                menuService.addMenuItem(new Deal("ITEM-104", urbanBurger.getId(),
                        "Burger Combo Box", "Double Smash Burger + Fries + Soda", 12.50,
                        "Double Smash Burger, Fries, Cola", 15));

                menuService.addMenuItem(new FoodItem("ITEM-105", spiceRoute.getId(),
                        "Chicken Tikka Biryani", "Fragrant basmati rice layered with smoky chicken tikka", 10.75, false, "Hot"));
                menuService.addMenuItem(new FoodItem("ITEM-106", spiceRoute.getId(),
                        "Paneer Masala Bowl", "Grilled cottage cheese in spiced tomato gravy with naan", 9.25, true, "Medium"));
                menuService.addMenuItem(new Beverage("ITEM-107", spiceRoute.getId(),
                        "Mango Lassi", "Sweet yogurt smoothie blended with Alphonso mango", 3.75, "350ml", true));
                menuService.addMenuItem(new Deal("ITEM-108", spiceRoute.getId(),
                        "Royal Feast Deal", "2 Biryanis + 2 Mango Lassi + Garlic Naan", 22.00,
                        "2x Chicken Biryani, 2x Mango Lassi, Naan", 20));
            }
        }

        if (riderRepo.isEmpty()) {
            riderService.addRider("Ali Raza", "0300-1112233", "Motorbike", 1.2);
            riderService.addRider("Sara Khan", "0301-4445566", "Scooter", 2.8);
            riderService.addRider("Usman Tariq", "0302-7778899", "Bicycle", 0.7);
        }
    }
}
