package smartDining;

import javax.swing.*;
import java.awt.*;

public class LiveStatusScreen extends JFrame {
    private JTextArea prepList;
    private JTextArea readyList;

    public LiveStatusScreen() {
        super("Dining Hall Live Status Screen");
        setSize(700, 500);
        setLayout(new GridLayout(1, 2));

        JPanel prepPanel = new JPanel(new BorderLayout());
        prepPanel.setBackground(new Color(255, 235, 156)); // Yellowish
        JLabel prepTitle = new JLabel("PREPARING", SwingConstants.CENTER);
        prepTitle.setFont(new Font("Arial", Font.BOLD, 28));
        prepList = new JTextArea("\n");
        prepList.setFont(new Font("Consolas", Font.BOLD, 48));
        prepList.setEditable(false);
        prepList.setBackground(prepPanel.getBackground());
        prepPanel.add(prepTitle, BorderLayout.NORTH);
        prepPanel.add(prepList, BorderLayout.CENTER);

        JPanel readyPanel = new JPanel(new BorderLayout());
        readyPanel.setBackground(new Color(198, 239, 206)); // Greenish
        JLabel readyTitle = new JLabel("READY FOR PICKUP", SwingConstants.CENTER);
        readyTitle.setFont(new Font("Arial", Font.BOLD, 28));
        readyList = new JTextArea("\n");
        readyList.setFont(new Font("Consolas", Font.BOLD, 48));
        readyList.setEditable(false);
        readyList.setBackground(readyPanel.getBackground());
        readyPanel.add(readyTitle, BorderLayout.NORTH);
        readyPanel.add(readyList, BorderLayout.CENTER);

        add(prepPanel);
        add(readyPanel);
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        
        // Subscribe to OrderManager to auto-update lists
        OrderManager.addUpdateListener(this::refreshDisplay);
        refreshDisplay();
    }
    
    private void refreshDisplay() {
        StringBuilder prepBuilder = new StringBuilder();
        StringBuilder readyBuilder = new StringBuilder();
        
        for (Order order : OrderManager.getActiveOrders()) {
            if ("Paid - Preparing".equals(order.getStatus())) {
                prepBuilder.append("   ").append(order.getOrderNo()).append("\n");
            } else if ("Ready for Pickup".equals(order.getStatus())) {
                readyBuilder.append("   ").append(order.getOrderNo()).append("\n");
            }
        }
        
        prepList.setText("\n" + prepBuilder.toString());
        readyList.setText("\n" + readyBuilder.toString());
        
        // In case it's not redrawn automatically
        revalidate();
        repaint();
    }
}
