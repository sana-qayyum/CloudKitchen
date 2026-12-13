package com.cloudkitchen.ui;

import com.cloudkitchen.facade.OrderFacade;
import com.cloudkitchen.proxy.MenuService;
import com.cloudkitchen.proxy.MenuServiceProxy;
import com.cloudkitchen.proxy.RealMenuService;
import com.cloudkitchen.repository.BrandRepository;
import com.cloudkitchen.repository.KitchenTicketRepository;
import com.cloudkitchen.repository.MenuRepository;
import com.cloudkitchen.repository.OrderRepository;
import com.cloudkitchen.repository.RiderRepository;
import com.cloudkitchen.service.BrandService;
import com.cloudkitchen.service.CartService;
import com.cloudkitchen.service.DataSeeder;
import com.cloudkitchen.service.KitchenService;
import com.cloudkitchen.service.OrderService;
import com.cloudkitchen.service.RiderService;
import java.util.ArrayList;
import java.util.List;

/**
 * Dependency container wiring repositories, services, patterns, and UI refresh listeners.
 */
public class AppContext {
    private final BrandService brandService;
    private final MenuService menuService;
    private final CartService cartService;
    private final OrderService orderService;
    private final KitchenService kitchenService;
    private final RiderService riderService;
    private final OrderFacade orderFacade;
    private final List<Runnable> refreshListeners = new ArrayList<>();

    public AppContext(String dataDir) {
        BrandRepository brandRepo = new BrandRepository(dataDir);
        MenuRepository menuRepo = new MenuRepository(dataDir);
        RiderRepository riderRepo = new RiderRepository(dataDir);
        OrderRepository orderRepo = new OrderRepository(dataDir);
        KitchenTicketRepository ticketRepo = new KitchenTicketRepository(dataDir);

        this.brandService = new BrandService(brandRepo);
        this.menuService = new MenuServiceProxy(new RealMenuService(menuRepo));
        this.cartService = new CartService();
        this.orderService = new OrderService(orderRepo);
        this.kitchenService = new KitchenService(ticketRepo, orderRepo);
        this.riderService = new RiderService(riderRepo, orderRepo);
        this.orderFacade = new OrderFacade(brandService, cartService, orderService, kitchenService, riderService);

        DataSeeder.seedIfEmpty(brandRepo, menuRepo, menuService, riderRepo, brandService, riderService);
    }

    public BrandService getBrandService() {
        return brandService;
    }

    public MenuService getMenuService() {
        return menuService;
    }

    public CartService getCartService() {
        return cartService;
    }

    public OrderService getOrderService() {
        return orderService;
    }

    public KitchenService getKitchenService() {
        return kitchenService;
    }

    public RiderService getRiderService() {
        return riderService;
    }

    public OrderFacade getOrderFacade() {
        return orderFacade;
    }

    public void addRefreshListener(Runnable listener) {
        refreshListeners.add(listener);
    }

    public void notifyDataChanged() {
        for (Runnable listener : refreshListeners) {
            listener.run();
        }
    }
}
