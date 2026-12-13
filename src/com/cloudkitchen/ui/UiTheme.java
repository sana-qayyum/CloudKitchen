package com.cloudkitchen.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Modern SaaS-inspired design system for Java Swing (premium gradient buttons with soft shadows,
 * focus-ring rounded input fields, dark-slate tooltips, and colored status pill renderers).
 */
public final class UiTheme {
    // Brand & Surface Palette
    public static final Color SIDEBAR_BG = new Color(15, 23, 42);        // Slate 900
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);     // Slate 800
    public static final Color SIDEBAR_ACTIVE = new Color(249, 115, 22);  // Vibrant Orange 500

    public static final Color PRIMARY = new Color(234, 88, 12);          // Food-tech Orange 600
    public static final Color PRIMARY_LIGHT = new Color(249, 115, 22);   // Orange 500
    public static final Color PRIMARY_DARK = new Color(194, 65, 12);     // Orange 700
    public static final Color INDIGO = new Color(79, 70, 229);           // Indigo 600
    public static final Color ACCENT = new Color(16, 185, 129);          // Emerald 500
    public static final Color WARNING = new Color(245, 158, 11);         // Amber 500
    public static final Color DANGER = new Color(239, 68, 68);           // Red 500

    public static final Color BG_LIGHT = new Color(241, 245, 249);       // Slate 100
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_COLOR = new Color(203, 213, 225);   // Slate 300
    public static final Color FOCUS_COLOR = new Color(249, 115, 22);     // Orange focus ring
    public static final Color ROW_ALT = new Color(248, 250, 252);        // Slate 50
    public static final Color TEXT_DARK = new Color(15, 23, 42);         // Slate 900
    public static final Color TEXT_MUTED = new Color(100, 116, 139);     // Slate 500

    // Typography
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font SECTION_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    private UiTheme() {
    }

    /**
     * Configures sleek dark-slate tooltips with snappy timing across the entire app.
     */
    public static void configureGlobalTooltips() {
        UIManager.put("ToolTip.background", SIDEBAR_BG);
        UIManager.put("ToolTip.foreground", new Color(248, 250, 252));
        UIManager.put("ToolTip.font", SMALL_FONT);
        UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        ToolTipManager.sharedInstance().setInitialDelay(250);
        ToolTipManager.sharedInstance().setDismissDelay(6000);
    }

    public static JButton primaryButton(String text) {
        return new ModernButton(text, PRIMARY_LIGHT, PRIMARY, PRIMARY_DARK, Color.WHITE);
    }

    public static JButton indigoButton(String text) {
        return new ModernButton(text, new Color(99, 102, 241), INDIGO, new Color(67, 56, 202), Color.WHITE);
    }

    public static JButton successButton(String text) {
        return new ModernButton(text, new Color(52, 211, 153), ACCENT, new Color(5, 150, 105), Color.WHITE);
    }

    public static JButton dangerButton(String text) {
        return new ModernButton(text, new Color(248, 113, 113), DANGER, new Color(220, 38, 38), Color.WHITE);
    }

    public static JButton secondaryButton(String text) {
        return new ModernButton(text, new Color(241, 245, 249), new Color(226, 232, 240), new Color(203, 213, 225), TEXT_DARK);
    }

    public static JPanel cardPanel(String title) {
        RoundedPanel panel = new RoundedPanel(14, CARD_BG, new Color(226, 232, 240));
        panel.setLayout(new java.awt.BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        if (title != null && !title.isBlank()) {
            JLabel header = new JLabel(title);
            header.setFont(SECTION_FONT);
            header.setForeground(TEXT_DARK);
            header.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
                    BorderFactory.createEmptyBorder(0, 0, 8, 0)
            ));
            panel.add(header, java.awt.BorderLayout.NORTH);
        }
        return panel;
    }

    public static Border cardBorder(String title) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                title,
                0,
                0,
                SECTION_FONT,
                TEXT_DARK
        );
    }

    public static JPanel createKpiCard(String label, JLabel valueLabel, Color accent) {
        RoundedPanel card = new RoundedPanel(14, CARD_BG, new Color(226, 232, 240));
        card.setLayout(new java.awt.BorderLayout(8, 6));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel strip = new JPanel();
        strip.setBackground(accent);
        strip.setPreferredSize(new Dimension(4, 38));

        JPanel textCol = new JPanel(new java.awt.GridLayout(2, 1, 2, 2));
        textCol.setOpaque(false);
        JLabel title = new JLabel(label);
        title.setFont(SMALL_FONT);
        title.setForeground(TEXT_MUTED);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(TEXT_DARK);
        textCol.add(title);
        textCol.add(valueLabel);

        card.add(strip, java.awt.BorderLayout.WEST);
        card.add(textCol, java.awt.BorderLayout.CENTER);
        return card;
    }

    /**
     * Styles a JTextField with rounded corners and an active orange focus ring.
     */
    public static void styleField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setForeground(TEXT_DARK);
        field.setBackground(Color.WHITE);
        field.setCaretColor(PRIMARY);
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 32));
        RoundedFieldBorder normalBorder = new RoundedFieldBorder(BORDER_COLOR, 1, 10);
        RoundedFieldBorder focusBorder = new RoundedFieldBorder(FOCUS_COLOR, 2, 10);
        field.setBorder(normalBorder);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(focusBorder);
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(normalBorder);
            }
        });
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setUI(new ModernComboBoxUI());
        combo.setFont(BODY_FONT);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_DARK);
        combo.setBorder(new RoundedFieldBorder(BORDER_COLOR, 1, 10));
        combo.setPreferredSize(new Dimension(Math.max(210, combo.getPreferredSize().width + 24), 34));
        combo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(BODY_FONT);
                lbl.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
                if (index == -1) {
                    // Closed combo box display: always crisp white & dark text (no gray focus box)
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(TEXT_DARK);
                } else if (isSelected) {
                    lbl.setBackground(new Color(255, 237, 213));
                    lbl.setForeground(PRIMARY_DARK);
                } else {
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(TEXT_DARK);
                }
                return lbl;
            }
        });
    }

    public static void styleSplitPane(JSplitPane splitPane) {
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        splitPane.setDividerSize(8);
        splitPane.setUI(new BasicSplitPaneUI() {
            @Override
            public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    @Override
                    public void paint(Graphics g) {
                        g.setColor(BG_LIGHT);
                        g.fillRect(0, 0, getWidth(), getHeight());
                    }
                };
            }
        });
    }

    public static void styleSpinner(JSpinner spinner) {
        spinner.setFont(BODY_FONT);
        spinner.setBorder(new RoundedFieldBorder(BORDER_COLOR, 1, 8));
        spinner.setPreferredSize(new Dimension(70, 32));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor def) {
            def.getTextField().setFont(BODY_FONT);
            def.getTextField().setHorizontalAlignment(SwingConstants.CENTER);
        }
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(226, 232, 240));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(255, 237, 213));
        table.setSelectionForeground(TEXT_DARK);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(BOLD_FONT);
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setForeground(TEXT_MUTED);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));

        table.setDefaultRenderer(Object.class, new ModernTableCellRenderer());
    }

    /**
     * Modern flat JComboBox UI with custom anti-aliased chevron arrow (no boxy Metal button).
     */
    private static class ModernComboBoxUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton arrow = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.setColor(TEXT_MUTED);
                    g2.setStroke(new java.awt.BasicStroke(1.8f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                    g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g2.dispose();
                }
            };
            arrow.setContentAreaFilled(false);
            arrow.setBorderPainted(false);
            arrow.setFocusPainted(false);
            arrow.setOpaque(false);
            arrow.setPreferredSize(new Dimension(26, 30));
            return arrow;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(Color.WHITE);
            g2.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            g2.dispose();
        }

        @Override
        public void paintCurrentValue(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
            super.paintCurrentValue(g, bounds, false);
        }
    }

    /**
     * Sleek food-delivery style [ - | 1 | + ] quantity stepper control.
     */
    public static class QuantityStepper extends RoundedPanel {
        private int value;
        private final int min;
        private final int max;
        private final JLabel valueLabel;

        public QuantityStepper(int initial, int min, int max) {
            super(10, Color.WHITE, BORDER_COLOR);
            this.value = initial;
            this.min = min;
            this.max = max;
            setLayout(new java.awt.BorderLayout(2, 0));
            setPreferredSize(new Dimension(112, 34));
            setBorder(BorderFactory.createEmptyBorder(2, 3, 2, 3));

            AbstractButton minusBtn = createStepButton("-");
            AbstractButton plusBtn = createStepButton("+");
            valueLabel = new JLabel(String.valueOf(value), SwingConstants.CENTER);
            valueLabel.setFont(BOLD_FONT);
            valueLabel.setForeground(TEXT_DARK);

            minusBtn.addActionListener(e -> {
                if (this.value > this.min) {
                    this.value--;
                    valueLabel.setText(String.valueOf(this.value));
                }
            });
            plusBtn.addActionListener(e -> {
                if (this.value < this.max) {
                    this.value++;
                    valueLabel.setText(String.valueOf(this.value));
                }
            });

            add(minusBtn, java.awt.BorderLayout.WEST);
            add(valueLabel, java.awt.BorderLayout.CENTER);
            add(plusBtn, java.awt.BorderLayout.EAST);
        }

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = Math.max(min, Math.min(max, value));
            valueLabel.setText(String.valueOf(this.value));
        }

        private JButton createStepButton(String symbol) {
            JButton btn = new JButton(symbol) {
                private boolean hovered = false;

                {
                    addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseEntered(MouseEvent e) {
                            hovered = true;
                            repaint();
                        }

                        @Override
                        public void mouseExited(MouseEvent e) {
                            hovered = false;
                            repaint();
                        }
                    });
                }

                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(hovered ? new Color(255, 237, 213) : new Color(241, 245, 249));
                    g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 8, 8);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
            btn.setForeground(PRIMARY_DARK);
            btn.setPreferredSize(new Dimension(30, 28));
            btn.setMargin(new Insets(0, 0, 0, 0));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            btn.setOpaque(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            return btn;
        }
    }

    /**
     * Rounded border with internal padding for crisp modern input fields.
     */
    private static class RoundedFieldBorder extends AbstractBorder {
        private final Color color;
        private final int thickness;
        private final int radius;

        RoundedFieldBorder(Color color, int thickness, int radius) {
            this.color = color;
            this.thickness = thickness;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            for (int i = 0; i < thickness; i++) {
                g2.drawRoundRect(x + i, y + i, width - 1 - (2 * i), height - 1 - (2 * i), radius, radius);
            }
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(5, 10, 5, 10);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(5, 10, 5, 10);
            return insets;
        }
    }

    /**
     * Rounded card container using anti-aliased Java2D painting.
     */
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bgColor;
        private final Color borderColor;

        public RoundedPanel(int radius, Color bgColor, Color borderColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Premium gradient rounded button with subtle bottom shadow and smooth hover/press states.
     */
    private static class ModernButton extends JButton {
        private final Color topBg;
        private final Color bottomBg;
        private final Color hoverBg;
        private boolean hovered = false;

        ModernButton(String text, Color topBg, Color bottomBg, Color hoverBg, Color fg) {
            super(text);
            this.topBg = topBg;
            this.bottomBg = bottomBg;
            this.hoverBg = hoverBg;
            setFont(BOLD_FONT);
            setForeground(fg);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(8, 16, 9, 16));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Soft bottom drop shadow
            g2.setColor(new Color(15, 23, 42, 32));
            g2.fillRoundRect(1, 3, w - 2, h - 3, 10, 10);

            int yOffset = getModel().isPressed() ? 1 : 0;
            if (getModel().isPressed()) {
                g2.setColor(hoverBg);
                g2.fillRoundRect(0, yOffset, w - 1, h - 3, 10, 10);
            } else if (hovered) {
                g2.setPaint(new GradientPaint(0, 0, topBg.brighter(), 0, h - 3, bottomBg));
                g2.fillRoundRect(0, 0, w - 1, h - 3, 10, 10);
            } else {
                g2.setPaint(new GradientPaint(0, 0, topBg, 0, h - 3, bottomBg));
                g2.fillRoundRect(0, 0, w - 1, h - 3, 10, 10);
            }

            // Subtle top highlight edge
            g2.setColor(new Color(255, 255, 255, 45));
            g2.drawRoundRect(0, yOffset, w - 2, h - 4, 10, 10);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Table cell renderer providing alternating row shading, padding, and colored status pills.
     */
    private static class ModernTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            label.setHorizontalAlignment(SwingConstants.LEFT);

            if (!isSelected) {
                label.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                label.setForeground(TEXT_DARK);
            }

            if (value != null) {
                String text = value.toString().trim();
                switch (text) {
                    case "PLACED" -> applyStatusStyle(label, new Color(29, 78, 216), new Color(219, 234, 254), isSelected);
                    case "PREPARING" -> applyStatusStyle(label, new Color(180, 83, 9), new Color(254, 243, 199), isSelected);
                    case "READY" -> applyStatusStyle(label, new Color(109, 40, 217), new Color(237, 233, 254), isSelected);
                    case "PICKED_UP" -> applyStatusStyle(label, new Color(14, 116, 144), new Color(207, 250, 254), isSelected);
                    case "DELIVERED", "Active", "Yes" -> applyStatusStyle(label, new Color(4, 120, 87), new Color(209, 250, 229), isSelected);
                    case "CANCELLED", "Inactive", "No" -> applyStatusStyle(label, new Color(185, 28, 28), new Color(254, 226, 226), isSelected);
                    default -> label.setFont(BODY_FONT);
                }
            }
            return label;
        }

        private void applyStatusStyle(JLabel label, Color fg, Color bg, boolean isSelected) {
            label.setFont(BOLD_FONT);
            if (!isSelected) {
                label.setForeground(fg);
                label.setBackground(bg);
            }
        }
    }
}
