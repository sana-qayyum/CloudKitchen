package com.cloudkitchen.ui;

import com.cloudkitchen.model.Order;
import com.cloudkitchen.model.OrderItem;
import com.cloudkitchen.model.OrderStatus;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

/**
 * Kitchen Staff Section: view incoming orders, accept preparation, and mark ready.
 */
public class KitchenPanel extends JPanel {
    private final AppContext context;
    private final DefaultTableModel orderTableModel;
    private final JTable orderTable;
    private final JTextArea detailArea;

    public KitchenPanel(AppContext context) {
        this.context = context;
        setLayout(new BorderLayout(14, 14));
        setBackground(UiTheme.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        orderTableModel = new DefaultTableModel(
                new String[]{"Order ID", "Ticket ID", "Brand", "Customer", "Status", "Created At"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        orderTable = new JTable(orderTableModel);
        UiTheme.styleTable(orderTable);
        JScrollPane orderScroll = new JScrollPane(orderTable);
        UiTheme.styleScrollPane(orderScroll);

        JPanel tablePanel = UiTheme.cardPanel("Incoming & Active Kitchen Orders");
        tablePanel.add(orderScroll, BorderLayout.CENTER);

        detailArea = new JTextArea();
        detailArea.setEditable(false);
        detailArea.setFont(UiTheme.BODY_FONT);
        detailArea.setForeground(UiTheme.TEXT_DARK);
        detailArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JScrollPane detailScroll = new JScrollPane(detailArea);
        UiTheme.styleScrollPane(detailScroll);

        JPanel detailPanel = UiTheme.cardPanel("Order & Kitchen Ticket Details");
        detailPanel.add(detailScroll, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tablePanel, detailPanel);
        splitPane.setResizeWeight(0.62);
        UiTheme.styleSplitPane(splitPane);
        add(splitPane, BorderLayout.CENTER);

        // Action Bar
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        actions.setOpaque(false);
        JButton acceptBtn = UiTheme.primaryButton("Accept Order (Start Preparing)");
        acceptBtn.setToolTipText("Transition selected order from PLACED to PREPARING");
        JButton readyBtn = UiTheme.successButton("Mark Order Ready");
        readyBtn.setToolTipText("Transition selected order from PREPARING to READY for rider pickup");
        JButton refreshBtn = UiTheme.secondaryButton("Refresh Queue");

        acceptBtn.addActionListener(e -> handleAcceptOrder());
        readyBtn.addActionListener(e -> handleMarkReady());
        refreshBtn.addActionListener(e -> refresh());

        actions.add(acceptBtn);
        actions.add(readyBtn);
        actions.add(refreshBtn);
        add(actions, BorderLayout.SOUTH);

        orderTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedOrderDetails();
            }
        });

        context.addRefreshListener(this::refresh);
        refresh();
    }

    private void handleAcceptOrder() {
        String orderId = getSelectedOrderId();
        if (orderId == null) {
            return;
        }
        try {
            context.getKitchenService().acceptOrder(orderId);
            JOptionPane.showMessageDialog(this, "Order " + orderId + " accepted for preparation.");
            context.notifyDataChanged();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kitchen Action Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleMarkReady() {
        String orderId = getSelectedOrderId();
        if (orderId == null) {
            return;
        }
        try {
            context.getKitchenService().markOrderReady(orderId);
            JOptionPane.showMessageDialog(this, "Order " + orderId + " is now READY for pickup.");
            context.notifyDataChanged();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kitchen Action Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getSelectedOrderId() {
        int row = orderTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an order first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return (String) orderTableModel.getValueAt(row, 0);
    }

    private void showSelectedOrderDetails() {
        int row = orderTable.getSelectedRow();
        if (row < 0) {
            detailArea.setText("");
            return;
        }
        String orderId = (String) orderTableModel.getValueAt(row, 0);
        Order o = context.getOrderService().getOrderById(orderId);
        StringBuilder sb = new StringBuilder();
        sb.append("Order ID: ").append(o.getOrderId())
                .append("  |  Ticket: ").append(o.getKitchenTicketId())
                .append("  |  Brand: ").append(o.getBrandName())
                .append("  |  Status: ").append(o.getStatus()).append("\n");
        sb.append("Customer: ").append(o.getCustomerName()).append("\n\nItems to Prepare:\n");
        for (OrderItem item : o.getItems()) {
            sb.append("  - ").append(item.getQuantity()).append("x ")
                    .append(item.getItemName()).append(" (").append(item.getCategory()).append(")\n");
        }
        detailArea.setText(sb.toString());
    }

    public void refresh() {
        orderTableModel.setRowCount(0);
        List<Order> orders = context.getOrderService().getAllOrders();
        for (Order o : orders) {
            if (o.getStatus() == OrderStatus.PLACED
                    || o.getStatus() == OrderStatus.PREPARING
                    || o.getStatus() == OrderStatus.READY) {
                orderTableModel.addRow(new Object[]{
                        o.getOrderId(),
                        o.getKitchenTicketId(),
                        o.getBrandName(),
                        o.getCustomerName(),
                        o.getStatus().name(),
                        o.getCreatedAt()
                });
            }
        }
        detailArea.setText("");
    }
}
