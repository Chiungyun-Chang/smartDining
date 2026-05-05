package smartDining;

/**
 * @author Chiungyun
 */

import javax.swing.*;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {}
            
            
            // 1. Launch Cart / FOH Ordering System
            CartGUI cartFrame = new CartGUI();
            cartFrame.setLocationRelativeTo(null);
            cartFrame.setVisible(true);
            
            // 2. Launch Kitchen BOH Processing System
            KitchenGUI kitchenFrame = new KitchenGUI();
            kitchenFrame.setLocationRelativeTo(null);
            kitchenFrame.setVisible(true);
            
            // 3. Launch Live Status Monitor Screen
            LiveStatusScreen statusFrame = new LiveStatusScreen();
            statusFrame.setLocationRelativeTo(null);
            statusFrame.setVisible(true);
        });
    }
}
