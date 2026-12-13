package com.cloudkitchen.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * Main Desktop Window with animated dark-slate sidebar navigation,
 * top status bar, and CardLayout workspace.
 */
public class CloudKitchenFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea = new JPanel(cardLayout);
    private final JLabel pageTitleLabel = new JLabel("Overview Dashboard");
    private final JLabel liveStatsLabel = new JLabel();
    private final List<NavButton> navButtons = new ArrayList<>();
    private final AppContext context;

    // Animated sidebar indicator state
    private float indicatorY = 0f;
    private float targetIndicatorY = 0f;
    private Timer slideTimer;
    private JPanel navListPanel;

    public CloudKitchenFrame(AppContext context) {
        this.context = context;
        setTitle("CloudKitchen Pro — Multi-Brand Food Delivery System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1340, 880);
        setMinimumSize(new Dimension(1120, 760));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Left Sidebar
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        // Right Main Area (Top Bar + Card Content)
        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setBackground(UiTheme.BG_LIGHT);
        rightContainer.add(createTopBar(), BorderLayout.NORTH);

        contentArea.setBackground(UiTheme.BG_LIGHT);
        contentArea.add(new DashboardPanel(context), "DASHBOARD");
        contentArea.add(new CustomerPanel(context), "CUSTOMER");
        contentArea.add(new KitchenPanel(context), "KITCHEN");
        contentArea.add(new RiderPanel(context), "RIDER");
        contentArea.add(new AdminPanel(context), "ADMIN");

        rightContainer.add(contentArea, BorderLayout.CENTER);
        add(rightContainer, BorderLayout.CENTER);

        context.addRefreshListener(this::updateTopStats);
        updateTopStats();
        selectNav(0, "DASHBOARD", "Overview Dashboard", false);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UiTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 18, 14));

        // Brand Logo Header
        JPanel logoPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        logoPanel.setOpaque(false);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(0, 6, 22, 6));

        JLabel brandTitle = new JLabel("CloudKitchen Pro");
        brandTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));
        brandTitle.setForeground(Color.WHITE);

        JLabel brandSub = new JLabel("Multi-Brand Delivery OS");
        brandSub.setFont(UiTheme.SMALL_FONT);
        brandSub.setForeground(new Color(148, 163, 184));

        logoPanel.add(brandTitle);
        logoPanel.add(brandSub);
        sidebar.add(logoPanel, BorderLayout.NORTH);

        // Animated Navigation Container (paints sliding active orange pill smoothly)
        navListPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (!navButtons.isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(UiTheme.SIDEBAR_ACTIVE);
                    g2.fillRoundRect(0, Math.round(indicatorY), getWidth(), 42, 10, 10);
                    g2.dispose();
                }
            }
        };
        navListPanel.setLayout(new BoxLayout(navListPanel, BoxLayout.Y_AXIS));
        navListPanel.setOpaque(false);

        addNavItem(navListPanel, "Dashboard", "DASHBOARD", "Overview Dashboard");
        addNavItem(navListPanel, "Customer Order", "CUSTOMER", "Customer Ordering & Tracking");
        addNavItem(navListPanel, "Kitchen Display", "KITCHEN", "Kitchen Preparation Queue");
        addNavItem(navListPanel, "Delivery Riders", "RIDER", "Rider Dispatch & Delivery");
        addNavItem(navListPanel, "Brand & Admin", "ADMIN", "Brand, Menu & System Admin");

        sidebar.add(navListPanel, BorderLayout.CENTER);

        // Sidebar Footer
        JPanel footer = new JPanel(new GridLayout(2, 1, 2, 2));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(30, 41, 59)),
                BorderFactory.createEmptyBorder(12, 6, 0, 6)
        ));
        JLabel tech = new JLabel("Java 21 • Swing UI");
        tech.setFont(UiTheme.SMALL_FONT);
        tech.setForeground(new Color(148, 163, 184));
        JLabel patterns = new JLabel("Facade • Strategy • Adapter • Proxy");
        patterns.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        patterns.setForeground(new Color(100, 116, 139));
        footer.add(tech);
        footer.add(patterns);
        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    private void addNavItem(JPanel container, String label, String cardKey, String pageTitle) {
        int index = navButtons.size();
        NavButton btn = new NavButton(label);
        btn.addActionListener(e -> selectNav(index, cardKey, pageTitle, true));
        navButtons.add(btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(6));
    }

    private void selectNav(int activeIndex, String cardKey, String pageTitle, boolean animate) {
        for (int i = 0; i < navButtons.size(); i++) {
            navButtons.get(i).setActive(i == activeIndex);
        }
        pageTitleLabel.setText(pageTitle);
        cardLayout.show(contentArea, cardKey);

        // Each nav button is 42px high + 6px strut = 48px stride
        targetIndicatorY = activeIndex * 48f;
        if (!animate) {
            indicatorY = targetIndicatorY;
            if (navListPanel != null) {
                navListPanel.repaint();
            }
            return;
        }

        if (slideTimer != null && slideTimer.isRunning()) {
            slideTimer.stop();
        }
        slideTimer = new Timer(14, e -> {
            float diff = targetIndicatorY - indicatorY;
            if (Math.abs(diff) < 0.8f) {
                indicatorY = targetIndicatorY;
                ((Timer) e.getSource()).stop();
            } else {
                indicatorY += diff * 0.28f;
            }
            navListPanel.repaint();
        });
        slideTimer.start();
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setPreferredSize(new Dimension(0, 58));
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        pageTitleLabel.setFont(UiTheme.TITLE_FONT);
        pageTitleLabel.setForeground(UiTheme.TEXT_DARK);

        liveStatsLabel.setFont(UiTheme.BOLD_FONT);
        liveStatsLabel.setForeground(UiTheme.PRIMARY);

        topBar.add(pageTitleLabel, BorderLayout.WEST);
        topBar.add(liveStatsLabel, BorderLayout.EAST);
        return topBar;
    }

    private void updateTopStats() {
        int brands = context.getBrandService().getActiveBrands().size();
        int pending = context.getOrderService().getPendingOrders().size();
        int total = context.getOrderService().getAllOrders().size();
        liveStatsLabel.setText(brands + " Active Brands  |  " + pending + " Pending  |  " + total + " Total Orders");
    }

    /**
     * Sidebar navigation button with smooth hover transition (active pill painted by parent).
     */
    private static class NavButton extends JButton {
        private boolean active = false;
        private float hoverAlpha = 0f;
        private Timer hoverTimer;

        NavButton(String text) {
            super("  " + text);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(new Color(203, 213, 225));
            setHorizontalAlignment(SwingConstants.LEFT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setMinimumSize(new Dimension(180, 42));
            setPreferredSize(new Dimension(205, 42));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    animateHover(1f);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    animateHover(0f);
                }
            });
        }

        private void animateHover(float target) {
            if (hoverTimer != null && hoverTimer.isRunning()) {
                hoverTimer.stop();
            }
            hoverTimer = new Timer(16, e -> {
                float diff = target - hoverAlpha;
                if (Math.abs(diff) < 0.08f) {
                    hoverAlpha = target;
                    ((Timer) e.getSource()).stop();
                } else {
                    hoverAlpha += diff * 0.3f;
                }
                repaint();
            });
            hoverTimer.start();
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : new Color(203, 213, 225));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (!active && hoverAlpha > 0.01f) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int alpha = Math.min(255, Math.max(0, Math.round(hoverAlpha * 180)));
                g2.setColor(new Color(30, 41, 59, alpha));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
