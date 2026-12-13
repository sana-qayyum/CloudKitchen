package com.cloudkitchen;

import com.cloudkitchen.ui.AppContext;
import com.cloudkitchen.ui.CloudKitchenFrame;
import com.cloudkitchen.ui.UiTheme;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point for the Cloud Kitchen Food Delivery System.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Cross-platform L&F ensures consistent custom colors, fonts, and rounded controls
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to default Swing look and feel
            }
            UiTheme.configureGlobalTooltips();
            AppContext context = new AppContext("data");
            CloudKitchenFrame frame = new CloudKitchenFrame(context);
            frame.setVisible(true);
        });
    }
}
