package com.cloudkitchen.ui;

import com.cloudkitchen.model.DeliveryPartner;
import com.cloudkitchen.model.Order;
import com.cloudkitchen.model.OrderStatus;
import com.cloudkitchen.strategy.LeastBusyRiderStrategy;
import com.cloudkitchen.strategy.NearestRiderStrategy;
import com.cloudkitchen.strategy.RiderAssignmentStrategy;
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
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Delivery Partner Section: manage rider assignment strategy and update pickup/delivery status.
 */
public class RiderPanel extends JPanel {
    private final AppContext context;
    private final DefaultTableModel ridersModel;
    private final DefaultTableModel ordersModel;
    private final JTable ordersTable;
    private final JComboBox<String> strategyCombo;

    public RiderPanel(AppContext context) {
        this.context = context;
        setLayout(new BorderLayout(14, 14));
        setBackground(UiTheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // Top Strategy Bar
        JPanel topBar = UiTheme.cardPanel(null);
        topBar.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 4));
        strategyCombo = new JComboBox<>(new String[]{"Nearest Rider", "Least Busy Rider"});
        UiTheme.styleCombo(strategyCombo);
        strategyCombo.setToolTipText("Strategy Pattern: choose how riders are assigned to new orders");
        strategyCombo.addActionListener(e -> {
            RiderAssignmentStrategy strategy = strategyCombo.getSelectedIndex() == 0
                    ? new NearestRiderStrategy()
                    : new LeastBusyRiderStrategy();
            context.getRiderService().setAssignmentStrategy(strategy);
        });
        JLabel stratLabel = new JLabel("Rider Assignment Strategy:");
        stratLabel.setFont(UiTheme.BOLD_FONT);
        topBar.add(stratLabel);
        topBar.add(strategyCombo);
        add(topBar, BorderLayout.NORTH);

        // Center Tables
        JPanel tablesPanel = new JPanel(new GridLayout(2, 1, 14, 14));
        tablesPanel.setOpaque(false);

        ordersModel = new DefaultTableModel(
                new String[]{"Order ID", "Assigned Rider", "Customer", "Delivery Address", "Distance (km)", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ordersTable = new JTable(ordersModel);
        UiTheme.styleTable(ordersTable);
        JScrollPane ordersScroll = new JScrollPane(ordersTable);
        UiTheme.styleScrollPane(ordersScroll);
        JPanel ordersCard = UiTheme.cardPanel("Assigned Delivery Orders");
        ordersCard.add(ordersScroll, BorderLayout.CENTER);

        ridersModel = new DefaultTableModel(
                new String[]{"Rider ID", "Name", "Vehicle", "Distance (km)", "Active Orders", "Available"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable ridersTable = new JTable(ridersModel);
        UiTheme.styleTable(ridersTable);
        JScrollPane ridersScroll = new JScrollPane(ridersTable);
        UiTheme.styleScrollPane(ridersScroll);
        JPanel ridersCard = UiTheme.cardPanel("Delivery Partners Fleet");
        ridersCard.add(ridersScroll, BorderLayout.CENTER);

        tablesPanel.add(ordersCard);
        tablesPanel.add(ridersCard);
        add(tablesPanel, BorderLayout.CENTER);

        // Bottom Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        actions.setOpaque(false);
        JButton pickupBtn = UiTheme.primaryButton("Mark Picked Up");
        pickupBtn.setToolTipText("Transition READY order to PICKED_UP");
        JButton deliveredBtn = UiTheme.successButton("Mark Delivered");
        deliveredBtn.setToolTipText("Transition PICKED_UP order to DELIVERED and free up rider");
        JButton refreshBtn = UiTheme.secondaryButton("Refresh");

        pickupBtn.addActionListener(e -> handlePickup());
        deliveredBtn.addActionListener(e -> handleDelivered());
        refreshBtn.addActionListener(e -> refresh());

        actions.add(pickupBtn);
        actions.add(deliveredBtn);
        actions.add(refreshBtn);
        add(actions, BorderLayout.SOUTH);

        context.addRefreshListener(this::refresh);
        refresh();
    }

    private void handlePickup() {
        String orderId = getSelectedOrderId();
        if (orderId == null) {
            return;
        }
        try {
            context.getRiderService().markPickedUp(orderId);
            JOptionPane.showMessageDialog(this, "Order " + orderId + " marked as PICKED_UP.");
            context.notifyDataChanged();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Delivery Action Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelivered() {
        String orderId = getSelectedOrderId();
        if (orderId == null) {
            return;
        }
        try {
            context.getRiderService().markDelivered(orderId);
            JOptionPane.showMessageDialog(this, "Order " + orderId + " marked as DELIVERED.");
            context.notifyDataChanged();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Delivery Action Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getSelectedOrderId() {
        int row = ordersTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an assigned order.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return (String) ordersModel.getValueAt(row, 0);
    }

    public void refresh() {
        ridersModel.setRowCount(0);
        for (DeliveryPartner r : context.getRiderService().getAllRiders()) {
            ridersModel.addRow(new Object[]{
                    r.getId(), r.getName(), r.getVehicleType(),
                    String.format("%.1f", r.getDistanceFromKitchenKm()),
                    r.getActiveOrdersCount(),
                    r.isAvailable() ? "Yes" : "No"
            });
        }

        ordersModel.setRowCount(0);
        for (Order o : context.getOrderService().getAllOrders()) {
            if (o.getStatus() == OrderStatus.READY
                    || o.getStatus() == OrderStatus.PICKED_UP
                    || o.getStatus() == OrderStatus.DELIVERED) {
                ordersModel.addRow(new Object[]{
                        o.getOrderId(),
                        o.getAssignedRiderName() == null ? "Unassigned" : o.getAssignedRiderName(),
                        o.getCustomerName(),
                        o.getDeliveryAddress(),
                        String.format("%.1f", o.getDistanceKm()),
                        o.getStatus().name()
                });
            }
        }
    }
}
