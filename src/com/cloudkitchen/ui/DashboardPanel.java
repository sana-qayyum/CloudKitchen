package com.cloudkitchen.ui;

import com.cloudkitchen.model.Order;
import com.cloudkitchen.model.VirtualBrand;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Main Dashboard displaying KPIs, available virtual brands, and recent order activity.
 */
public class DashboardPanel extends JPanel {
    private final AppContext context;
    private final JLabel brandsCountLabel = new JLabel("0");
    private final JLabel totalOrdersLabel = new JLabel("0");
    private final JLabel pendingOrdersLabel = new JLabel("0");
    private final JLabel ridersCountLabel = new JLabel("0");

    private final DefaultTableModel brandsTableModel;
    private final DefaultTableModel activityTableModel;

    public DashboardPanel(AppContext context) {
        this.context = context;
        setLayout(new BorderLayout(16, 16));
        setBackground(UiTheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // Top KPI Row
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 14));
        kpiRow.setOpaque(false);
        kpiRow.add(UiTheme.createKpiCard("Virtual Brands", brandsCountLabel, UiTheme.PRIMARY));
        kpiRow.add(UiTheme.createKpiCard("Total Orders", totalOrdersLabel, UiTheme.INDIGO));
        kpiRow.add(UiTheme.createKpiCard("Pending Orders", pendingOrdersLabel, UiTheme.WARNING));
        kpiRow.add(UiTheme.createKpiCard("Delivery Riders", ridersCountLabel, UiTheme.ACCENT));
        add(kpiRow, BorderLayout.NORTH);

        // Center Split: Brands & Recent Activity
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 16, 16));
        centerPanel.setOpaque(false);

        brandsTableModel = new DefaultTableModel(new String[]{"Brand ID", "Brand Name", "Cuisine", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable brandsTable = new JTable(brandsTableModel);
        UiTheme.styleTable(brandsTable);
        JScrollPane brandsScroll = new JScrollPane(brandsTable);
        UiTheme.styleScrollPane(brandsScroll);

        JPanel brandsCard = UiTheme.cardPanel("Virtual Brands in Cloud Kitchen");
        brandsCard.add(brandsScroll, BorderLayout.CENTER);

        activityTableModel = new DefaultTableModel(
                new String[]{"Order ID", "Brand", "Customer", "Total", "Status", "Rider"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable activityTable = new JTable(activityTableModel);
        UiTheme.styleTable(activityTable);
        JScrollPane activityScroll = new JScrollPane(activityTable);
        UiTheme.styleScrollPane(activityScroll);

        JPanel activityCard = UiTheme.cardPanel("Recent Order Activity");
        activityCard.add(activityScroll, BorderLayout.CENTER);

        centerPanel.add(brandsCard);
        centerPanel.add(activityCard);
        add(centerPanel, BorderLayout.CENTER);

        context.addRefreshListener(this::refresh);
        refresh();
    }

    public void refresh() {
        List<VirtualBrand> brands = context.getBrandService().getAllBrands();
        List<Order> allOrders = context.getOrderService().getAllOrders();
        List<Order> pending = context.getOrderService().getPendingOrders();
        int ridersCount = context.getRiderService().getAllRiders().size();

        brandsCountLabel.setText(String.valueOf(brands.size()));
        totalOrdersLabel.setText(String.valueOf(allOrders.size()));
        pendingOrdersLabel.setText(String.valueOf(pending.size()));
        ridersCountLabel.setText(String.valueOf(ridersCount));

        brandsTableModel.setRowCount(0);
        for (VirtualBrand b : brands) {
            brandsTableModel.addRow(new Object[]{
                    b.getId(), b.getName(), b.getCuisineType(), b.isActive() ? "Active" : "Inactive"
            });
        }

        activityTableModel.setRowCount(0);
        for (int i = allOrders.size() - 1; i >= 0; i--) {
            Order o = allOrders.get(i);
            activityTableModel.addRow(new Object[]{
                    o.getOrderId(),
                    o.getBrandName(),
                    o.getCustomerName(),
                    String.format("$%.2f", o.getTotalAmount()),
                    o.getStatus().name(),
                    o.getAssignedRiderName() == null ? "Unassigned" : o.getAssignedRiderName()
            });
        }
    }
}
