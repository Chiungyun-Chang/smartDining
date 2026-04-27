package smartDining;

import javax.swing.*;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {}
            
            // 1. Launch Cart / FOH Ordering System
            CartGUI cartFrame = new CartGUI();
            cartFrame.setLocation(20, 20);
            cartFrame.setVisible(true);
            
            // 2. Launch Kitchen BOH Processing System
            KitchenGUI kitchenFrame = new KitchenGUI();
            kitchenFrame.setLocation(20, 20); // Opens on top, user can drag it
            kitchenFrame.setVisible(true);
            
            // 3. Launch Live Status Monitor Screen
            LiveStatusScreen statusFrame = new LiveStatusScreen();
            statusFrame.setLocation(20, 20); // Opens on top, user can drag it
            statusFrame.setVisible(true);
        });
    }
}
