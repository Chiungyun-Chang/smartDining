package smartDining;

import javax.swing.*;
import java.awt.*;

public class StaticStatusScreen {
    public static void display() {
        // Run completely independent of Student ordering flow to illustrate the dashboard
        JFrame frame = new JFrame("Student Pickup Monitor - Static Sample");
        frame.setSize(600, 400);
        frame.setLayout(new GridLayout(1, 2));

        JPanel prepPanel = new JPanel(new BorderLayout());
        prepPanel.setBackground(new Color(255, 235, 156)); // Yellowish
        JLabel prepTitle = new JLabel("PREPARING", SwingConstants.CENTER);
        prepTitle.setFont(new Font("Arial", Font.BOLD, 24));
        JTextArea prepList = new JTextArea("\n   4470\n   8192\n   1055\n   3234");
        prepList.setFont(new Font("Consolas", Font.BOLD, 36));
        prepList.setEditable(false);
        prepList.setBackground(prepPanel.getBackground());
        prepPanel.add(prepTitle, BorderLayout.NORTH);
        prepPanel.add(prepList, BorderLayout.CENTER);

        JPanel readyPanel = new JPanel(new BorderLayout());
        readyPanel.setBackground(new Color(198, 239, 206)); // Greenish
        JLabel readyTitle = new JLabel("READY", SwingConstants.CENTER);
        readyTitle.setFont(new Font("Arial", Font.BOLD, 24));
        JTextArea readyList = new JTextArea("\n   9021\n   1244");
        readyList.setFont(new Font("Consolas", Font.BOLD, 36));
        readyList.setEditable(false);
        readyList.setBackground(readyPanel.getBackground());
        readyPanel.add(readyTitle, BorderLayout.NORTH);
        readyPanel.add(readyList, BorderLayout.CENTER);

        frame.add(prepPanel);
        frame.add(readyPanel);
        
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 
        frame.setLocationRelativeTo(null); // Center on screen
        frame.setVisible(true);
    }
}
