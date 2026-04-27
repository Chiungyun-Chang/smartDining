package smartDining;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;

public class CartGUI extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainCardPanel;
    private JLabel promoBannerLabel;
    private int currentPromoIndex = 0;
    private String[] promoImages = {"images/promo_burger.png", "images/promo_pizza.png", "images/promo_salad.png"};

    private Order currentOrder;
    private Student currentStudent;

    // Component references
    private JTable cartTable;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;
    private JEditorPane receiptArea;
    private JLabel studentInfoLabel;
    private JLabel paymentTotalLabel;
    private JButton creditCardBtn;
    private JButton mealPlanBtn;

    static class ProductOption {
        String id;
        String name;
        double price;
        boolean isDrink;
        
        public ProductOption(String id, String name, double price, boolean isDrink) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.isDrink = isDrink;
        }
    }

    public CartGUI() {
        super("Smart Dining Customer Journey");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 750);
        setLayout(new BorderLayout());
        
        // 1. Promotions (Rotating Banner)
        promoBannerLabel = new JLabel();
        promoBannerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        promoBannerLabel.setPreferredSize(new Dimension(900, 200));
        refreshPromoImage();
        add(promoBannerLabel, BorderLayout.NORTH);
        
        Timer promoTimer = new Timer(3000, e -> {
            currentPromoIndex = (currentPromoIndex + 1) % promoImages.length;
            refreshPromoImage();
        });
        promoTimer.start();
        
        // Main Card Layout Panel
        cardLayout = new CardLayout();
        mainCardPanel = new JPanel(cardLayout);
        
        mainCardPanel.add(createWelcomePanel(), "WELCOME");
        mainCardPanel.add(createOrderPanel(), "ORDER");
        mainCardPanel.add(createPaymentPanel(), "PAYMENT");
        mainCardPanel.add(createReceiptPanel(), "RECEIPT");
        
        add(mainCardPanel, BorderLayout.CENTER);
        
        resetOrder();
    }
    
    private void refreshPromoImage() {
        File imgFile = new File(promoImages[currentPromoIndex]);
        if (imgFile.exists()) {
            ImageIcon icon = new ImageIcon(imgFile.getAbsolutePath());
            Image img = icon.getImage().getScaledInstance(900, 200, Image.SCALE_SMOOTH);
            promoBannerLabel.setIcon(new ImageIcon(img));
            promoBannerLabel.setText("");
        } else {
            promoBannerLabel.setText("--- PROMOTION BANNER " + (currentPromoIndex+1) + " ---");
            promoBannerLabel.setOpaque(true);
            promoBannerLabel.setBackground(new Color(255, 200, 200));
        }
    }
    
    private void resetOrder() {
        currentOrder = new Order("ORD-" + (int)(Math.random() * 10000));
        currentStudent = null;
        if (tableModel != null) {
            tableModel.setRowCount(0);
        }
        if (totalLabel != null) {
            totalLabel.setText("Grand Total: $0.00");
        }
        if (creditCardBtn != null) {
            creditCardBtn.setVisible(false); // Hide CC option initially
        }
        cardLayout.show(mainCardPanel, "WELCOME");
    }

    // 2. Authentication Flow (Tap ID First)
    private JPanel createWelcomePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 10, 30, 10);
        
        JLabel welcomeTitle = new JLabel("Welcome to Smart Dining");
        welcomeTitle.setFont(new Font("Arial", Font.BOLD, 36));
        welcomeTitle.setForeground(new Color(0, 51, 102));
        
        JLabel subtitle = new JLabel("Please verify your student status to begin.");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 24));
        
        JButton studentBtn = new JButton("Tap or Scan Student ID");
        studentBtn.setFont(new Font("Arial", Font.BOLD, 22));
        studentBtn.setBackground(new Color(0, 122, 204));   // Bold Blue
        studentBtn.setForeground(Color.WHITE);
        studentBtn.setPreferredSize(new Dimension(380, 65));
        studentBtn.setOpaque(true);
        studentBtn.setBorderPainted(false);
        
        studentBtn.addActionListener(e -> {
            // Using a student with limited balance to test the credit card fallback flow if needed!
            // Change it back to 50.00 to pass initially, or prompt user.
            currentStudent = new Student("S12345678", 50.00); 
            studentInfoLabel.setText("Student Info: " + currentStudent.getStudentId() + " | Meal Plan Balance: $" + String.format("%.2f", currentStudent.getBalance()));
            cardLayout.show(mainCardPanel, "ORDER");
        });
        
        JButton guestBtn = new JButton("Continue as Guest");
        guestBtn.setFont(new Font("Arial", Font.BOLD, 18));
        guestBtn.setBackground(new Color(230, 126, 34));    // Warm Orange
        guestBtn.setForeground(Color.WHITE);
        guestBtn.setPreferredSize(new Dimension(380, 50));
        guestBtn.setOpaque(true);
        guestBtn.setBorderPainted(false);
        
        guestBtn.addActionListener(e -> {
            currentStudent = new Student("GUEST", 0); // Dummy Guest
            studentInfoLabel.setText("Guest | No Meal Plan Access");
            cardLayout.show(mainCardPanel, "ORDER");
        });
        
        panel.add(welcomeTitle, gbc);
        panel.add(subtitle, gbc);
        panel.add(studentBtn, gbc);
        gbc.insets = new Insets(0, 10, 10, 10);
        panel.add(guestBtn, gbc);
        
        return panel;
    }

    // 4. Category Flow (Tabbed Menu)
    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        studentInfoLabel = new JLabel("Student Info...");
        studentInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        topPanel.add(studentInfoLabel);
        panel.add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Item ID", "Name", "Qty", "Price", "Total"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        cartTable = new JTable(tableModel);
        panel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        // Right Panel (Categories via JTabbedPane)
        JTabbedPane categoryTabs = new JTabbedPane();
        categoryTabs.setPreferredSize(new Dimension(400, getHeight()));
        
        categoryTabs.addTab("Meals", createMenuCategoryPanel(new ProductOption[]{
            new ProductOption("ME-01", "Chicken Burger", 8.49, false),
            new ProductOption("ME-02", "Beef Burger", 8.99, false),
            new ProductOption("ME-03", "Cheese Pizza", 4.49, false),
            new ProductOption("ME-04", "Chicken Wrap", 7.29, false)
        }));
        
        categoryTabs.addTab("Drinks", createMenuCategoryPanel(new ProductOption[]{
            new ProductOption("DR-01", "Bottled Water", 2.49, true),
            new ProductOption("DR-02", "Sparkling Water", 2.99, true),
            new ProductOption("DR-03", "Cold Brew Coffee", 4.49, true),
            new ProductOption("DR-04", "Sprite", 2.00, true)
        }));
        
        categoryTabs.addTab("Sides", createMenuCategoryPanel(new ProductOption[]{
            new ProductOption("SD-01", "Fries", 2.99, false),
            new ProductOption("SD-02", "Side Salad", 3.49, false),
            new ProductOption("SD-03", "Mashed Potatoes", 3.99, false),
            new ProductOption("SD-04", "Protein Bar", 3.49, false)
        }));
        
        JPanel rightWrapper = new JPanel(new BorderLayout());
        rightWrapper.add(categoryTabs, BorderLayout.CENTER);
        
        JPanel cartEditsPanel = new JPanel(new FlowLayout());
        JButton editQtyBtn = new JButton("Edit Selected");
        editQtyBtn.addActionListener(e -> editSelectedItem());
        JButton removeBtn = new JButton("Remove Selected");
        removeBtn.addActionListener(e -> removeSelectedItem());
        cartEditsPanel.add(editQtyBtn);
        cartEditsPanel.add(removeBtn);
        rightWrapper.add(cartEditsPanel, BorderLayout.SOUTH);

        panel.add(rightWrapper, BorderLayout.EAST);

        // Bottom Panel
        JPanel bottomPanel = new JPanel(new BorderLayout());
        totalLabel = new JLabel("Grand Total: $0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bottomPanel.add(totalLabel, BorderLayout.WEST);

        JButton reviewBtn = new JButton("Review & Place Order");
        reviewBtn.setFont(new Font("Arial", Font.BOLD, 16));
        reviewBtn.setBackground(new Color(220, 50, 50));    // Bold Red
        reviewBtn.setForeground(Color.WHITE);
        reviewBtn.setOpaque(true);
        reviewBtn.setBorderPainted(false);
        reviewBtn.addActionListener(e -> {
            if (currentOrder.getCartItems().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Your cart is empty!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            paymentTotalLabel.setText("Total Amount Due: $" + String.format("%.2f", currentOrder.calculateGrandTotal()));
            // Show/hide payment buttons based on user type
            boolean isGuest = currentStudent.getStudentId().equals("GUEST");
            mealPlanBtn.setVisible(!isGuest);
            creditCardBtn.setVisible(isGuest); // Guests see Credit Card directly
            if (!isGuest) creditCardBtn.setVisible(false); // Reset fallback for students
            cardLayout.show(mainCardPanel, "PAYMENT");
        });
        bottomPanel.add(reviewBtn, BorderLayout.EAST);

        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }
    
    private JPanel createMenuCategoryPanel(ProductOption[] items) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        for (ProductOption opt : items) {
            JButton btn = new JButton("<html><center>" + opt.name + "<br>$" + opt.price + "</center></html>");
            btn.setBackground(new Color(240, 248, 255));
            btn.addActionListener(e -> {
                MenuItem item = opt.isDrink ? 
                    new DrinkItem(opt.id, opt.name, opt.price, "Standard") : 
                    new FoodItem(opt.id, opt.name, opt.price);
                addItem(item);
            });
            panel.add(btn);
        }
        return panel;
    }

    // 3. Payment Logic (Primary: Meal Plan -> Fallback: Credit Card)
    private JPanel createPaymentPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(15, 15, 15, 15);
        
        JLabel title = new JLabel("Payment Processing");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        
        paymentTotalLabel = new JLabel("Total Amount Due: $0.00");
        paymentTotalLabel.setFont(new Font("Arial", Font.BOLD, 22));
        paymentTotalLabel.setForeground(Color.RED);
        
        mealPlanBtn = new JButton("Pay with Meal Plan");
        mealPlanBtn.setFont(new Font("Arial", Font.BOLD, 18));
        mealPlanBtn.setBackground(new Color(39, 174, 96));   // Forest Green
        mealPlanBtn.setForeground(Color.WHITE);
        mealPlanBtn.setPreferredSize(new Dimension(300, 55));
        mealPlanBtn.setOpaque(true);
        mealPlanBtn.setBorderPainted(false);
        
        creditCardBtn = new JButton("Pay with Credit Card");
        creditCardBtn.setFont(new Font("Arial", Font.BOLD, 18));
        creditCardBtn.setBackground(new Color(142, 68, 173));  // Deep Purple
        creditCardBtn.setForeground(Color.WHITE);
        creditCardBtn.setPreferredSize(new Dimension(300, 55));
        creditCardBtn.setOpaque(true);
        creditCardBtn.setBorderPainted(false);
        creditCardBtn.setVisible(false); // Hidden by default!
        
        JButton backBtn = new JButton("Edit Order");
        backBtn.addActionListener(e -> cardLayout.show(mainCardPanel, "ORDER"));
        
        mealPlanBtn.addActionListener(e -> {
            Payment payment = new MealPlanPayment(currentOrder.calculateGrandTotal());
            boolean success = payment.processTransaction(currentStudent);
            if (success) {
                finalizeCheckout();
            } else {
                JOptionPane.showMessageDialog(this, "Insufficient Meal Plan Balance!\nPlease select another payment method.", "Payment Declined", JOptionPane.ERROR_MESSAGE);
                creditCardBtn.setVisible(true); // Trigger Secondary Credit Card option
            }
        });
        
        creditCardBtn.addActionListener(e -> {
            Payment payment = new CreditCardPayment(currentOrder.calculateGrandTotal());
            boolean success = payment.processTransaction(currentStudent);
            if (success) finalizeCheckout();
        });
        
        panel.add(title, gbc);
        panel.add(paymentTotalLabel, gbc);
        panel.add(mealPlanBtn, gbc);
        panel.add(creditCardBtn, gbc);
        panel.add(backBtn, gbc);
        
        return panel;
    }
    
    private void finalizeCheckout() {
        currentOrder.setStatus("Paid - Preparing");
        OrderManager.addOrder(currentOrder); // Inject into real-time system
        
        JOptionPane.showMessageDialog(this,
                "Payment Approved!\nPrinting receipt...",
                "Receipt Notification",
                JOptionPane.INFORMATION_MESSAGE);
        
        receiptArea.setText(currentOrder.generateReceipt(currentStudent));
        cardLayout.show(mainCardPanel, "RECEIPT");
    }

    private JPanel createReceiptPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        receiptArea = new JEditorPane();
        receiptArea.setContentType("text/html");
        receiptArea.setEditable(false);
        receiptArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.add(receiptArea);
        panel.add(new JScrollPane(centerWrapper), BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel();
        JButton newOrderBtn = new JButton("Start New Order");
        newOrderBtn.setFont(new Font("Arial", Font.BOLD, 18));
        newOrderBtn.addActionListener(e -> resetOrder());
        bottomPanel.add(newOrderBtn);
        
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    // --- Helper methods for Order Panel logic ---

    private void addItem(MenuItem item) {
        boolean exists = false;
        for (MenuItem cartItem : currentOrder.getCartItems()) {
            if (cartItem.getItemId().equals(item.getItemId())) {
                currentOrder.editItemQuantity(item.getItemId(), cartItem.getQuantity() + 1);
                exists = true;
                break;
            }
        }
        if (!exists) {
            currentOrder.addItem(item);
        }
        refreshTable();
    }

    private void editSelectedItem() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow != -1) {
            String itemId = (String) tableModel.getValueAt(selectedRow, 0);
            MenuItem selectedItem = getCartItemById(itemId);
            if (selectedItem != null) {
                String input = JOptionPane.showInputDialog(this, 
                    "Enter new quantity for " + selectedItem.getName() + ":", 
                    selectedItem.getQuantity());
                try {
                    if (input != null) {
                        int newQty = Integer.parseInt(input);
                        if (newQty > 0) {
                            currentOrder.editItemQuantity(itemId, newQty);
                        } else {
                            currentOrder.removeItem(itemId);
                        }
                        refreshTable();
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an item to edit.", "Notice", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void removeSelectedItem() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow != -1) {
            String itemId = (String) tableModel.getValueAt(selectedRow, 0);
            currentOrder.removeItem(itemId);
            refreshTable();
        } else {
            JOptionPane.showMessageDialog(this, "Please select an item to remove.", "Notice", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private MenuItem getCartItemById(String itemId) {
        for (MenuItem item : currentOrder.getCartItems()) {
            if (item.getItemId().equals(itemId)) return item;
        }
        return null;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (MenuItem item : currentOrder.getCartItems()) {
            tableModel.addRow(new Object[]{
                item.getItemId(),
                item.getName() + (item.getCustomizations() != null && !item.getCustomizations().isEmpty() ? " (" + item.getCustomizations() + ")" : ""),
                item.getQuantity(),
                String.format("$%.2f", item.calculateItemTotal() / item.getQuantity()),
                String.format("$%.2f", item.calculateItemTotal())
            });
        }
        totalLabel.setText(String.format("Grand Total: $%.2f", currentOrder.calculateGrandTotal()));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {}
            CartGUI gui = new CartGUI();
            gui.setLocationRelativeTo(null);
            gui.setVisible(true);
        });
    }
}
