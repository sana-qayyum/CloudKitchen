package com.cloudkitchen.ui;

import com.cloudkitchen.adapter.CardPaymentAdapter;
import com.cloudkitchen.adapter.PaymentProcessor;
import com.cloudkitchen.adapter.WalletPaymentAdapter;
import com.cloudkitchen.model.Cart;
import com.cloudkitchen.model.CartItem;
import com.cloudkitchen.model.MenuItem;
import com.cloudkitchen.model.Order;
import com.cloudkitchen.model.OrderItem;
import com.cloudkitchen.model.VirtualBrand;
import com.cloudkitchen.strategy.DeliveryFeeStrategy;
import com.cloudkitchen.strategy.DistanceBasedDeliveryFeeStrategy;
import com.cloudkitchen.strategy.FlatDeliveryFeeStrategy;
import com.cloudkitchen.strategy.PeakHourDeliveryFeeStrategy;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Customer Section: browse virtual brands, manage shopping cart, checkout via OrderFacade,
 * and track order status & history.
 */
public class CustomerPanel extends JPanel {
    private final AppContext context;

    private final JComboBox<VirtualBrand> brandCombo = new JComboBox<>();
    private final JLabel brandDescLabel = new JLabel(" ");
    private final JLabel cacheStatusLabel = new JLabel("Proxy Cache: IDLE");

    private final DefaultTableModel menuModel;
    private final JTable menuTable;
    private final UiTheme.QuantityStepper qtyStepper = new UiTheme.QuantityStepper(1, 1, 20);

    private final DefaultTableModel cartModel;
    private final JTable cartTable;
    private final JLabel subtotalLabel = new JLabel("$0.00");
    private final JLabel feeLabel = new JLabel("$0.00");
    private final JLabel totalLabel = new JLabel("$0.00");

    private final JTextField customerNameField = new JTextField("Ayesha Siddiqui");
    private final JTextField addressField = new JTextField("House 12, Street 4, Gulberg");
    private final JTextField distanceField = new JTextField("4.0");
    private final JComboBox<String> feeStrategyCombo = new JComboBox<>(
            new String[]{"Flat Delivery Fee ($3.00)", "Distance-Based ($1.50 + $0.80/km)", "Peak-Hour Surge (1.5x)"});
    private final JComboBox<String> paymentMethodCombo = new JComboBox<>(
            new String[]{"Card Payment", "Digital Wallet"});
    private final JTextField paymentRefField = new JTextField("4242111122223333");

    private final DefaultTableModel historyModel;
    private final JTable historyTable;
    private final JTextArea trackingArea = new JTextArea();

    private List<MenuItem> currentBrandMenu = List.of();

    public CustomerPanel(AppContext context) {
        this.context = context;
        setLayout(new BorderLayout(12, 12));
        setBackground(UiTheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Style inputs
        UiTheme.styleCombo(brandCombo);
        UiTheme.styleCombo(feeStrategyCombo);
        UiTheme.styleCombo(paymentMethodCombo);
        UiTheme.styleField(customerNameField);
        UiTheme.styleField(addressField);
        UiTheme.styleField(distanceField);
        UiTheme.styleField(paymentRefField);
        qtyStepper.setToolTipText("Use - and + to adjust quantity (1 to 20)");

        brandCombo.setToolTipText("Switch between virtual restaurant brands");
        feeStrategyCombo.setToolTipText("Strategy Pattern: dynamically calculates delivery fee");
        paymentMethodCombo.setToolTipText("Adapter Pattern: choose Card or Digital Wallet");
        paymentRefField.setToolTipText("Card >= 8 digits (not 0000...) or Wallet ID (use FAIL to simulate decline)");
        distanceField.setToolTipText("Simulated delivery distance in kilometers");
        cacheStatusLabel.setToolTipText("Proxy Pattern: shows CACHE MISS on first load, CACHE HIT on repeat");

        // Top: Brand selector + Proxy cache badge
        JPanel brandBar = UiTheme.cardPanel(null);
        brandBar.setLayout(new BorderLayout(10, 4));

        JPanel leftBrand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        leftBrand.setOpaque(false);
        JLabel brandLbl = new JLabel("Virtual Brand:");
        brandLbl.setFont(UiTheme.BOLD_FONT);
        leftBrand.add(brandLbl);
        leftBrand.add(brandCombo);
        JButton loadMenuBtn = UiTheme.indigoButton("Load Menu");
        loadMenuBtn.setToolTipText("Reload selected brand menu through MenuServiceProxy");
        loadMenuBtn.addActionListener(e -> loadSelectedBrandMenu());
        leftBrand.add(loadMenuBtn);
        brandDescLabel.setFont(UiTheme.SMALL_FONT);
        brandDescLabel.setForeground(UiTheme.TEXT_MUTED);
        leftBrand.add(brandDescLabel);

        cacheStatusLabel.setFont(UiTheme.BOLD_FONT);
        cacheStatusLabel.setForeground(UiTheme.INDIGO);
        cacheStatusLabel.setOpaque(true);
        cacheStatusLabel.setBackground(new Color(238, 242, 255));
        cacheStatusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        JPanel rightCache = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        rightCache.setOpaque(false);
        rightCache.add(cacheStatusLabel);

        brandBar.add(leftBrand, BorderLayout.WEST);
        brandBar.add(rightCache, BorderLayout.EAST);
        add(brandBar, BorderLayout.NORTH);

        // Middle Split: Menu (left) | Cart & Checkout (right)
        menuModel = new DefaultTableModel(new String[]{"ID", "Item", "Category", "Price", "Details", "Available"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        menuTable = new JTable(menuModel);
        UiTheme.styleTable(menuTable);
        menuTable.getColumnModel().getColumn(0).setPreferredWidth(68);
        menuTable.getColumnModel().getColumn(1).setPreferredWidth(155);
        menuTable.getColumnModel().getColumn(2).setPreferredWidth(75);
        menuTable.getColumnModel().getColumn(3).setPreferredWidth(62);
        menuTable.getColumnModel().getColumn(4).setPreferredWidth(215);
        menuTable.getColumnModel().getColumn(5).setPreferredWidth(62);
        menuTable.setFillsViewportHeight(true);
        menuTable.setRowHeight(36);
        JScrollPane menuScroll = new JScrollPane(menuTable);
        UiTheme.styleScrollPane(menuScroll);
        menuScroll.setPreferredSize(new Dimension(0, 220));

        JPanel menuPanel = UiTheme.cardPanel("Brand Menu");
        menuPanel.add(menuScroll, BorderLayout.CENTER);

        JPanel addCartBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        addCartBar.setOpaque(false);
        JLabel qtyLbl = new JLabel("Quantity:");
        qtyLbl.setFont(UiTheme.BOLD_FONT);
        addCartBar.add(qtyLbl);
        addCartBar.add(qtyStepper);
        JButton addToCartBtn = UiTheme.primaryButton("Add to Cart");
        addToCartBtn.setToolTipText("Add selected menu item with chosen quantity to cart");
        addToCartBtn.addActionListener(e -> handleAddToCart());
        addCartBar.add(addToCartBtn);
        menuPanel.add(addCartBar, BorderLayout.SOUTH);

        // Cart + Checkout Panel
        cartModel = new DefaultTableModel(new String[]{"ID", "Item", "Qty", "Price", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        cartTable = new JTable(cartModel);
        UiTheme.styleTable(cartTable);
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(65);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        cartTable.getColumnModel().getColumn(2).setPreferredWidth(45);
        cartTable.getColumnModel().getColumn(3).setPreferredWidth(65);
        cartTable.getColumnModel().getColumn(4).setPreferredWidth(68);
        cartTable.setFillsViewportHeight(true);
        cartTable.setRowHeight(36);
        JScrollPane cartScroll = new JScrollPane(cartTable);
        UiTheme.styleScrollPane(cartScroll);
        cartScroll.setPreferredSize(new Dimension(0, 110));
        cartScroll.setMinimumSize(new Dimension(0, 90));

        JPanel cartPanel = UiTheme.cardPanel("Shopping Cart & Checkout");
        JPanel cartTableWrap = new JPanel(new BorderLayout(4, 4));
        cartTableWrap.setOpaque(false);
        cartTableWrap.add(cartScroll, BorderLayout.CENTER);
        cartPanel.add(cartTableWrap, BorderLayout.CENTER);

        JPanel cartBtnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        cartBtnRow.setOpaque(false);
        JButton updateQtyBtn = UiTheme.secondaryButton("Update Qty");
        JButton removeBtn = UiTheme.secondaryButton("Remove");
        JButton clearBtn = UiTheme.dangerButton("Clear Cart");
        updateQtyBtn.addActionListener(e -> handleUpdateQty());
        removeBtn.addActionListener(e -> handleRemoveItem());
        clearBtn.addActionListener(e -> {
            context.getCartService().clearCart();
            refreshCart();
        });
        cartBtnRow.add(updateQtyBtn);
        cartBtnRow.add(removeBtn);
        cartBtnRow.add(clearBtn);

        JPanel checkoutForm = new JPanel(new GridLayout(3, 2, 12, 8));
        checkoutForm.setOpaque(false);
        checkoutForm.setBorder(BorderFactory.createEmptyBorder(4, 2, 8, 2));
        checkoutForm.add(createCheckoutField("Customer Name", customerNameField));
        checkoutForm.add(createCheckoutField("Delivery Address", addressField));
        checkoutForm.add(createCheckoutField("Distance (km)", distanceField));
        checkoutForm.add(createCheckoutField("Delivery Strategy", feeStrategyCombo));
        checkoutForm.add(createCheckoutField("Payment Method", paymentMethodCombo));
        checkoutForm.add(createCheckoutField("Card / Wallet Reference", paymentRefField));

        JPanel totalsBar = new JPanel(new GridLayout(1, 4, 8, 0));
        totalsBar.setOpaque(false);
        totalsBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)));
        subtotalLabel.setFont(UiTheme.BOLD_FONT);
        feeLabel.setFont(UiTheme.BOLD_FONT);
        totalsBar.add(createTotalCell("Subtotal", subtotalLabel));
        totalsBar.add(createTotalCell("Delivery", feeLabel));
        totalLabel.setFont(UiTheme.SECTION_FONT);
        totalLabel.setForeground(UiTheme.PRIMARY);
        totalsBar.add(createTotalCell("Total", totalLabel));

        JButton placeOrderBtn = UiTheme.successButton("Place Order");
        placeOrderBtn.setToolTipText("Facade Pattern: validates cart, pays, creates ticket, assigns rider & saves");
        placeOrderBtn.addActionListener(e -> handlePlaceOrder());
        JPanel orderButtonCell = new JPanel(new BorderLayout());
        orderButtonCell.setOpaque(false);
        orderButtonCell.setBorder(BorderFactory.createEmptyBorder(8, 4, 0, 0));
        placeOrderBtn.setPreferredSize(new Dimension(150, 38));
        orderButtonCell.add(placeOrderBtn, BorderLayout.CENTER);
        totalsBar.add(orderButtonCell);

        feeStrategyCombo.addActionListener(e -> refreshTotals());
        distanceField.addActionListener(e -> refreshTotals());

        cartTableWrap.add(cartBtnRow, BorderLayout.SOUTH);

        JPanel cartSouth = new JPanel(new BorderLayout(4, 4));
        cartSouth.setOpaque(false);
        cartSouth.add(checkoutForm, BorderLayout.CENTER);
        cartSouth.add(totalsBar, BorderLayout.SOUTH);
        cartPanel.add(cartSouth, BorderLayout.SOUTH);

        JSplitPane middleSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, menuPanel, cartPanel);
        middleSplit.setResizeWeight(0.50);
        middleSplit.setContinuousLayout(true);
        middleSplit.setMinimumSize(new Dimension(0, 390));
        UiTheme.styleSplitPane(middleSplit);

        // Bottom: Order Tracking & History
        historyModel = new DefaultTableModel(
                new String[]{"Order ID", "Brand", "Total", "Payment", "Rider", "Status", "Created"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        historyTable = new JTable(historyModel);
        UiTheme.styleTable(historyTable);
        historyTable.setFillsViewportHeight(true);
        historyTable.setRowHeight(36);
        historyTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showOrderTracking();
            }
        });
        JScrollPane historyScroll = new JScrollPane(historyTable);
        UiTheme.styleScrollPane(historyScroll);
        historyScroll.setPreferredSize(new Dimension(0, 150));
        historyTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        trackingArea.setEditable(false);
        trackingArea.setFont(UiTheme.BODY_FONT);
        trackingArea.setForeground(UiTheme.TEXT_DARK);
        trackingArea.setLineWrap(true);
        trackingArea.setWrapStyleWord(true);
        trackingArea.setBackground(new Color(248, 250, 252));
        trackingArea.setText("Select an order to view its live tracking details.");
        trackingArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JScrollPane trackingScroll = new JScrollPane(trackingArea);
        UiTheme.styleScrollPane(trackingScroll);
        trackingScroll.setPreferredSize(new Dimension(0, 150));

        JPanel historyLeft = UiTheme.cardPanel("Order History (Saved Locally)");
        historyLeft.add(historyScroll, BorderLayout.CENTER);
        JPanel histBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        histBtns.setOpaque(false);
        JButton cancelOrderBtn = UiTheme.dangerButton("Cancel Selected Order");
        cancelOrderBtn.addActionListener(e -> handleCancelOrder());
        histBtns.add(cancelOrderBtn);
        historyLeft.add(histBtns, BorderLayout.SOUTH);

        JPanel trackingRight = UiTheme.cardPanel("Live Order Tracking & Progress");
        trackingRight.add(trackingScroll, BorderLayout.CENTER);

        JSplitPane bottomSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, historyLeft, trackingRight);
        bottomSplit.setResizeWeight(0.62);
        bottomSplit.setContinuousLayout(true);
        bottomSplit.setMinimumSize(new Dimension(0, 180));
        UiTheme.styleSplitPane(bottomSplit);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, middleSplit, bottomSplit);
        mainSplit.setResizeWeight(0.70);
        mainSplit.setContinuousLayout(true);
        UiTheme.styleSplitPane(mainSplit);
        add(mainSplit, BorderLayout.CENTER);

        // Set balanced divider positions after the window has been laid out.
        // This prevents the cards from leaving large unused gaps at common window sizes.
        SwingUtilities.invokeLater(() -> {
            middleSplit.setDividerLocation(0.50);
            bottomSplit.setDividerLocation(0.62);
            mainSplit.setDividerLocation(0.68);
        });

        brandCombo.addActionListener(e -> {
            if (brandCombo.getSelectedItem() != null) {
                loadSelectedBrandMenu();
            }
        });

        context.addRefreshListener(this::refreshAll);
        refreshAll();
    }

    private JPanel createCheckoutField(String labelText, java.awt.Component component) {
        JPanel fieldPanel = new JPanel(new BorderLayout(0, 5));
        fieldPanel.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(UiTheme.SMALL_FONT);
        label.setForeground(UiTheme.TEXT_MUTED);
        fieldPanel.add(label, BorderLayout.NORTH);
        fieldPanel.add(component, BorderLayout.CENTER);
        return fieldPanel;
    }

    private JPanel createTotalCell(String labelText, JLabel valueLabel) {
        JPanel cell = new JPanel(new GridLayout(2, 1, 0, 2));
        cell.setOpaque(false);
        cell.setBorder(BorderFactory.createEmptyBorder(8, 6, 4, 6));
        JLabel label = new JLabel(labelText);
        label.setFont(UiTheme.SMALL_FONT);
        label.setForeground(UiTheme.TEXT_MUTED);
        valueLabel.setForeground(UiTheme.TEXT_DARK);
        cell.add(label);
        cell.add(valueLabel);
        return cell;
    }

    private void loadSelectedBrandMenu() {
        VirtualBrand brand = (VirtualBrand) brandCombo.getSelectedItem();
        if (brand == null) {
            return;
        }
        brandDescLabel.setText(brand.getDescription());
        currentBrandMenu = context.getMenuService().getMenuByBrand(brand.getId());
        String status = context.getMenuService().getLastCacheStatus();
        cacheStatusLabel.setText("Proxy: " + status);
        if (status.startsWith("CACHE HIT")) {
            cacheStatusLabel.setForeground(new Color(4, 120, 87));
            cacheStatusLabel.setBackground(new Color(209, 250, 229));
        } else {
            cacheStatusLabel.setForeground(new Color(180, 83, 9));
            cacheStatusLabel.setBackground(new Color(254, 243, 199));
        }

        menuModel.setRowCount(0);
        for (MenuItem m : currentBrandMenu) {
            menuModel.addRow(new Object[]{
                    m.getId(), m.getName(), m.getCategory(),
                    String.format("$%.2f", m.getPrice()),
                    m.getDisplayDetails(),
                    m.isAvailable() ? "Yes" : "No"
            });
        }
    }

    private void handleAddToCart() {
        int row = menuTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a menu item first.");
            return;
        }
        MenuItem item = currentBrandMenu.get(row);
        int qty = qtyStepper.getValue();
        try {
            context.getCartService().addItem(item, qty);
            qtyStepper.setValue(1);
            refreshCart();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cart Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdateQty() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an item in the cart first.");
            return;
        }
        String itemId = (String) cartModel.getValueAt(row, 0);
        String input = JOptionPane.showInputDialog(this, "Enter new quantity:");
        if (input == null) {
            return;
        }
        try {
            int qty = Integer.parseInt(input.trim());
            context.getCartService().updateQuantity(itemId, qty);
            refreshCart();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cart Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRemoveItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an item in the cart to remove.");
            return;
        }
        String itemId = (String) cartModel.getValueAt(row, 0);
        context.getCartService().removeItem(itemId);
        refreshCart();
    }

    private DeliveryFeeStrategy getSelectedFeeStrategy() {
        return switch (feeStrategyCombo.getSelectedIndex()) {
            case 1 -> new DistanceBasedDeliveryFeeStrategy();
            case 2 -> new PeakHourDeliveryFeeStrategy();
            default -> new FlatDeliveryFeeStrategy();
        };
    }

    private PaymentProcessor getSelectedPaymentProcessor() {
        return paymentMethodCombo.getSelectedIndex() == 0
                ? new CardPaymentAdapter()
                : new WalletPaymentAdapter();
    }

    private double parseDistance() {
        try {
            double d = Double.parseDouble(distanceField.getText().trim());
            return Math.max(0.0, d);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private void refreshTotals() {
        Cart cart = context.getCartService().getCart();
        double subtotal = cart.getSubtotal();
        double fee = cart.isEmpty() ? 0.0 : getSelectedFeeStrategy().calculateFee(subtotal, parseDistance());
        double total = subtotal + fee;
        subtotalLabel.setText(String.format("$%.2f", subtotal));
        feeLabel.setText(String.format("$%.2f", fee));
        totalLabel.setText(String.format("$%.2f", total));
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        for (CartItem ci : context.getCartService().getCart().getItems()) {
            cartModel.addRow(new Object[]{
                    ci.getMenuItem().getId(),
                    ci.getMenuItem().getName(),
                    ci.getQuantity(),
                    String.format("$%.2f", ci.getMenuItem().getPrice()),
                    String.format("$%.2f", ci.getLineTotal())
            });
        }
        refreshTotals();
    }

    private void handlePlaceOrder() {
        try {
            double distance = Double.parseDouble(distanceField.getText().trim());
            Order order = context.getOrderFacade().placeOrder(
                    customerNameField.getText(),
                    addressField.getText(),
                    distance,
                    getSelectedFeeStrategy(),
                    getSelectedPaymentProcessor(),
                    paymentRefField.getText()
            );

            JOptionPane.showMessageDialog(this,
                    "Order Placed Successfully!\n"
                            + "Order ID: " + order.getOrderId() + "\n"
                            + "Kitchen Ticket: " + order.getKitchenTicketId() + "\n"
                            + "Assigned Rider: " + order.getAssignedRiderName() + "\n"
                            + "Total Paid: $" + String.format("%.2f", order.getTotalAmount()),
                    "Order Confirmation",
                    JOptionPane.INFORMATION_MESSAGE);
            context.notifyDataChanged();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric distance.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Checkout Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleCancelOrder() {
        int row = historyTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an order to cancel.");
            return;
        }
        String orderId = (String) historyModel.getValueAt(row, 0);
        try {
            context.getOrderService().cancelOrder(orderId, "Cancelled by customer");
            JOptionPane.showMessageDialog(this, "Order " + orderId + " cancelled.");
            context.notifyDataChanged();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cancel Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showOrderTracking() {
        int row = historyTable.getSelectedRow();
        if (row < 0) {
            trackingArea.setText("Select an order to view its live tracking details.");
            return;
        }
        String orderId = (String) historyModel.getValueAt(row, 0);
        Order o = context.getOrderService().getOrderById(orderId);
        StringBuilder sb = new StringBuilder();
        sb.append("Order: ").append(o.getOrderId()).append(" | Status: ").append(o.getStatus()).append("\n");
        sb.append("Brand: ").append(o.getBrandName()).append("\n");
        sb.append("Rider: ").append(o.getAssignedRiderName() == null ? "Pending" : o.getAssignedRiderName()).append("\n");
        sb.append("Strategy: ").append(o.getDeliveryStrategyName()).append("\n");
        sb.append("Payment: ").append(o.getPaymentMethod()).append(" (").append(o.getPaymentTransactionId()).append(")\n\n");
        sb.append("Items:\n");
        for (OrderItem item : o.getItems()) {
            sb.append("  - ").append(item.getQuantity()).append("x ").append(item.getItemName())
                    .append(" ($").append(String.format("%.2f", item.getLineTotal())).append(")\n");
        }
        sb.append("\nProgress History:\n");
        for (String h : o.getStatusHistory()) {
            sb.append("  * ").append(h).append("\n");
        }
        trackingArea.setText(sb.toString());
    }

    private void refreshAll() {
        VirtualBrand current = (VirtualBrand) brandCombo.getSelectedItem();
        brandCombo.removeAllItems();
        for (VirtualBrand b : context.getBrandService().getActiveBrands()) {
            brandCombo.addItem(b);
            if (current != null && current.getId().equals(b.getId())) {
                brandCombo.setSelectedItem(b);
            }
        }
        loadSelectedBrandMenu();
        refreshCart();

        historyModel.setRowCount(0);
        List<Order> orders = context.getOrderService().getAllOrders();
        for (int i = orders.size() - 1; i >= 0; i--) {
            Order o = orders.get(i);
            historyModel.addRow(new Object[]{
                    o.getOrderId(),
                    o.getBrandName(),
                    String.format("$%.2f", o.getTotalAmount()),
                    o.getPaymentMethod(),
                    o.getAssignedRiderName() == null ? "Unassigned" : o.getAssignedRiderName(),
                    o.getStatus().name(),
                    o.getCreatedAt()
            });
        }
        trackingArea.setText("Select an order to view its live tracking details.");
    }
}
