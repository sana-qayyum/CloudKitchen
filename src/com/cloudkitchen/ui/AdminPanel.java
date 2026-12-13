package com.cloudkitchen.ui;

import com.cloudkitchen.model.Beverage;
import com.cloudkitchen.model.Deal;
import com.cloudkitchen.model.DeliveryPartner;
import com.cloudkitchen.model.FoodItem;
import com.cloudkitchen.model.MenuItem;
import com.cloudkitchen.model.Order;
import com.cloudkitchen.model.VirtualBrand;
import com.cloudkitchen.util.IdGenerator;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Admin / Brand Manager Section: manage virtual brands, menu items, riders, and view all orders.
 */
public class AdminPanel extends JPanel {
    private final AppContext context;

    private final DefaultTableModel brandsModel;
    private final DefaultTableModel menuModel;
    private final DefaultTableModel ridersModel;
    private final DefaultTableModel ordersModel;

    private final JComboBox<VirtualBrand> menuBrandCombo = new JComboBox<>();
    private final JTable menuTable;

    public AdminPanel(AppContext context) {
        this.context = context;
        setLayout(new BorderLayout(12, 12));
        setBackground(UiTheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JTabbedPane adminTabs = new JTabbedPane();
        adminTabs.setFont(UiTheme.BOLD_FONT);
        adminTabs.setBackground(UiTheme.CARD_BG);

        brandsModel = new DefaultTableModel(new String[]{"ID", "Name", "Cuisine", "Description", "Active"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        adminTabs.addTab("Manage Brands", createBrandsTab());

        menuModel = new DefaultTableModel(new String[]{"ID", "Brand ID", "Name", "Category", "Price", "Details", "Available"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        menuTable = new JTable(menuModel);
        UiTheme.styleTable(menuTable);
        adminTabs.addTab("Manage Menu Items", createMenuTab());

        ridersModel = new DefaultTableModel(new String[]{"ID", "Name", "Phone", "Vehicle", "Distance (km)", "Active Orders"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        adminTabs.addTab("Manage Riders", createRidersTab());

        ordersModel = new DefaultTableModel(
                new String[]{"Order ID", "Brand", "Customer", "Subtotal", "Fee", "Total", "Payment", "Status", "Rider"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable ordersTable = new JTable(ordersModel);
        UiTheme.styleTable(ordersTable);
        JScrollPane ordersScroll = new JScrollPane(ordersTable);
        UiTheme.styleScrollPane(ordersScroll);
        JPanel ordersPanel = UiTheme.cardPanel("All Orders Ledger");
        ordersPanel.add(ordersScroll, BorderLayout.CENTER);
        adminTabs.addTab("All Orders", ordersPanel);

        add(adminTabs, BorderLayout.CENTER);
        context.addRefreshListener(this::refresh);
        refresh();
    }

    private JPanel createBrandsTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UiTheme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));

        JTable table = new JTable(brandsModel);
        UiTheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        UiTheme.styleScrollPane(scroll);
        JPanel tableCard = UiTheme.cardPanel("Virtual Brands");
        tableCard.add(scroll, BorderLayout.CENTER);
        panel.add(tableCard, BorderLayout.CENTER);

        JPanel formCard = UiTheme.cardPanel("Add New Virtual Brand");
        JPanel form = new JPanel(new GridLayout(2, 4, 10, 8));
        form.setOpaque(false);
        JTextField nameField = new JTextField();
        JTextField cuisineField = new JTextField();
        JTextField descField = new JTextField();
        UiTheme.styleField(nameField);
        UiTheme.styleField(cuisineField);
        UiTheme.styleField(descField);
        JButton addBtn = UiTheme.primaryButton("Add Brand");

        form.add(new JLabel("Brand Name:"));
        form.add(nameField);
        form.add(new JLabel("Cuisine Type:"));
        form.add(cuisineField);
        form.add(new JLabel("Description:"));
        form.add(descField);
        form.add(new JLabel(""));
        form.add(addBtn);

        addBtn.addActionListener(e -> {
            try {
                context.getBrandService().createBrand(nameField.getText(), cuisineField.getText(), descField.getText());
                nameField.setText("");
                cuisineField.setText("");
                descField.setText("");
                JOptionPane.showMessageDialog(this, "Virtual brand added.");
                context.notifyDataChanged();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        formCard.add(form, BorderLayout.CENTER);
        panel.add(formCard, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createMenuTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UiTheme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));

        JScrollPane scroll = new JScrollPane(menuTable);
        UiTheme.styleScrollPane(scroll);
        JPanel tableCard = UiTheme.cardPanel("Menu Catalogue");
        tableCard.add(scroll, BorderLayout.CENTER);
        panel.add(tableCard, BorderLayout.CENTER);

        JPanel formCard = UiTheme.cardPanel("Add or Update Menu Item");
        JPanel form = new JPanel(new GridLayout(4, 4, 10, 8));
        form.setOpaque(false);

        JComboBox<String> categoryCombo = new JComboBox<>(new String[]{"Food", "Beverage", "Deal"});
        UiTheme.styleCombo(menuBrandCombo);
        UiTheme.styleCombo(categoryCombo);
        JTextField nameField = new JTextField();
        JTextField descField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField extraField = new JTextField("Medium");
        UiTheme.styleField(nameField);
        UiTheme.styleField(descField);
        UiTheme.styleField(priceField);
        UiTheme.styleField(extraField);

        JButton addBtn = UiTheme.primaryButton("Add Item");
        JButton updatePriceBtn = UiTheme.indigoButton("Update Price");
        JButton toggleAvailBtn = UiTheme.secondaryButton("Toggle Availability");

        form.add(new JLabel("Brand:"));
        form.add(menuBrandCombo);
        form.add(new JLabel("Category:"));
        form.add(categoryCombo);

        form.add(new JLabel("Item Name:"));
        form.add(nameField);
        form.add(new JLabel("Price ($):"));
        form.add(priceField);

        form.add(new JLabel("Description:"));
        form.add(descField);
        form.add(new JLabel("Spice / Size / Included:"));
        form.add(extraField);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setOpaque(false);
        btnRow.add(addBtn);
        btnRow.add(updatePriceBtn);
        btnRow.add(toggleAvailBtn);
        form.add(new JLabel("Actions:"));
        form.add(btnRow);

        addBtn.addActionListener(e -> {
            try {
                VirtualBrand brand = (VirtualBrand) menuBrandCombo.getSelectedItem();
                if (brand == null) {
                    throw new IllegalStateException("Select a brand first.");
                }
                double price = Double.parseDouble(priceField.getText().trim());
                String cat = (String) categoryCombo.getSelectedItem();
                String extra = extraField.getText().trim().isEmpty() ? "Standard" : extraField.getText().trim();
                String id = IdGenerator.nextItemId();

                MenuItem item = switch (cat) {
                    case "Beverage" -> new Beverage(id, brand.getId(), nameField.getText(), descField.getText(), price, extra, true);
                    case "Deal" -> new Deal(id, brand.getId(), nameField.getText(), descField.getText(), price, extra, 15);
                    default -> new FoodItem(id, brand.getId(), nameField.getText(), descField.getText(), price, false, extra);
                };

                context.getMenuService().addMenuItem(item);
                nameField.setText("");
                descField.setText("");
                priceField.setText("");
                JOptionPane.showMessageDialog(this, "Menu item added & brand cache invalidated.");
                context.notifyDataChanged();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Menu Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        updatePriceBtn.addActionListener(e -> {
            int row = menuTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a menu item from the table first.");
                return;
            }
            String itemId = (String) menuModel.getValueAt(row, 0);
            String input = JOptionPane.showInputDialog(this, "Enter new price for " + itemId + ":");
            if (input == null) {
                return;
            }
            try {
                double newPrice = Double.parseDouble(input.trim());
                MenuItem item = context.getMenuService().getMenuItemById(itemId);
                item.setPrice(newPrice);
                context.getMenuService().updateMenuItem(item);
                JOptionPane.showMessageDialog(this, "Price updated & cache invalidated.");
                context.notifyDataChanged();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Update Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        toggleAvailBtn.addActionListener(e -> {
            int row = menuTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a menu item from the table first.");
                return;
            }
            String itemId = (String) menuModel.getValueAt(row, 0);
            try {
                MenuItem item = context.getMenuService().getMenuItemById(itemId);
                item.setAvailable(!item.isAvailable());
                context.getMenuService().updateMenuItem(item);
                context.notifyDataChanged();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Update Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        formCard.add(form, BorderLayout.CENTER);
        panel.add(formCard, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createRidersTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UiTheme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 4, 4, 4));

        JTable table = new JTable(ridersModel);
        UiTheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        UiTheme.styleScrollPane(scroll);
        JPanel tableCard = UiTheme.cardPanel("Registered Delivery Riders");
        tableCard.add(scroll, BorderLayout.CENTER);
        panel.add(tableCard, BorderLayout.CENTER);

        JPanel formCard = UiTheme.cardPanel("Add Delivery Rider");
        JPanel form = new JPanel(new GridLayout(2, 4, 10, 8));
        form.setOpaque(false);
        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField vehicleField = new JTextField("Motorbike");
        JTextField distField = new JTextField("1.5");
        UiTheme.styleField(nameField);
        UiTheme.styleField(phoneField);
        UiTheme.styleField(vehicleField);
        UiTheme.styleField(distField);
        JButton addBtn = UiTheme.primaryButton("Add Rider");

        form.add(new JLabel("Rider Name:"));
        form.add(nameField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Vehicle:"));
        form.add(vehicleField);
        form.add(new JLabel("Distance (km):"));
        form.add(distField);

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        btnWrap.setOpaque(false);
        btnWrap.add(addBtn);

        addBtn.addActionListener(e -> {
            try {
                double dist = Double.parseDouble(distField.getText().trim());
                context.getRiderService().addRider(nameField.getText(), phoneField.getText(), vehicleField.getText(), dist);
                nameField.setText("");
                phoneField.setText("");
                JOptionPane.showMessageDialog(this, "Rider added.");
                context.notifyDataChanged();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Rider Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        formCard.add(form, BorderLayout.CENTER);
        formCard.add(btnWrap, BorderLayout.SOUTH);
        panel.add(formCard, BorderLayout.SOUTH);
        return panel;
    }

    public void refresh() {
        brandsModel.setRowCount(0);
        VirtualBrand selectedBrand = (VirtualBrand) menuBrandCombo.getSelectedItem();
        menuBrandCombo.removeAllItems();
        for (VirtualBrand b : context.getBrandService().getAllBrands()) {
            brandsModel.addRow(new Object[]{b.getId(), b.getName(), b.getCuisineType(), b.getDescription(), b.isActive() ? "Active" : "Inactive"});
            menuBrandCombo.addItem(b);
            if (selectedBrand != null && selectedBrand.getId().equals(b.getId())) {
                menuBrandCombo.setSelectedItem(b);
            }
        }

        menuModel.setRowCount(0);
        for (MenuItem m : context.getMenuService().getAllMenuItems()) {
            menuModel.addRow(new Object[]{
                    m.getId(), m.getBrandId(), m.getName(), m.getCategory(),
                    String.format("$%.2f", m.getPrice()), m.getDisplayDetails(), m.isAvailable() ? "Yes" : "No"
            });
        }

        ridersModel.setRowCount(0);
        for (DeliveryPartner r : context.getRiderService().getAllRiders()) {
            ridersModel.addRow(new Object[]{
                    r.getId(), r.getName(), r.getPhone(), r.getVehicleType(),
                    String.format("%.1f", r.getDistanceFromKitchenKm()), r.getActiveOrdersCount()
            });
        }

        ordersModel.setRowCount(0);
        for (Order o : context.getOrderService().getAllOrders()) {
            ordersModel.addRow(new Object[]{
                    o.getOrderId(), o.getBrandName(), o.getCustomerName(),
                    String.format("$%.2f", o.getSubtotal()),
                    String.format("$%.2f", o.getDeliveryFee()),
                    String.format("$%.2f", o.getTotalAmount()),
                    o.getPaymentMethod(), o.getStatus().name(),
                    o.getAssignedRiderName() == null ? "Unassigned" : o.getAssignedRiderName()
            });
        }
    }
}
