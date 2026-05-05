package smartDining;

/**
 * @author Chiungyun
 */

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;

public class CartGUI extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainCardPanel;
    private JLabel promoBannerLabel;
    private int currentPromoIndex = 0;
    private String[] promoImages = {"images/promo_burger.png", "images/promo_pizza.png", "images/promo_salad.png"};

    private Order currentOrder;
    private Student currentStudent;

    private JPanel cartCardsPanel;
    private JLabel totalLabel;
    private JEditorPane receiptArea;
    private JLabel studentInfoLabel;
    private JLabel paymentTotalLabel;
    private JButton creditCardBtn;
    private JButton mealPlanBtn;
    private double mealPlanDeducted;
    private double remainingAmount;
    private JLabel creditCardAmountLabel;
    private JLabel insufficientWarningLabel;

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

        mainCardPanel.add(createIdentitySelectPanel(), "IDENTITY_SELECT");
        mainCardPanel.add(createTapStudentCardPanel(), "TAP_STUDENT_CARD");
        mainCardPanel.add(createOrderPanel(), "ORDER");
        mainCardPanel.add(createReviewOrderPanel(), "REVIEW_ORDER");
        mainCardPanel.add(createPaymentPanel(), "PAYMENT");
        mainCardPanel.add(createTapCreditCardPanel(), "TAP_CREDIT_CARD");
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
        mealPlanDeducted = 0;
        remainingAmount = 0;
        if (cartCardsPanel != null) {
            refreshCartCards();
        }
        if (totalLabel != null) {
            totalLabel.setText("Grand Total: $0.00");
        }
        if (creditCardBtn != null) {
            creditCardBtn.setVisible(false);
        }
        if (insufficientWarningLabel != null) {
            insufficientWarningLabel.setText(" ");
        }
        if (mealPlanBtn != null) {
            mealPlanBtn.setVisible(true);
        }
        syncMenuScreenQuantities();
        updateMenuScreenCartSummary();
        cardLayout.show(mainCardPanel, "IDENTITY_SELECT");
    }

    // ============================================
    // 1. Identity Selection
    // ============================================
    private JPanel createIdentitySelectPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 10, 30, 10);

        JLabel welcomeTitle = new JLabel("Welcome to Smart Dining");
        welcomeTitle.setFont(new Font("Arial", Font.BOLD, 36));
        welcomeTitle.setForeground(new Color(0, 51, 102));

        JLabel subtitle = new JLabel("Please select your identity to begin.");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 24));

        JButton studentBtn = new RoundedButton("I am a Student");
        studentBtn.setFont(new Font("Arial", Font.BOLD, 22));
        studentBtn.setBackground(new Color(0, 122, 204));
        studentBtn.setForeground(Color.WHITE);
        studentBtn.setPreferredSize(new Dimension(380, 65));
        studentBtn.setOpaque(true);
        studentBtn.setBorderPainted(false);
        studentBtn.addActionListener(e -> cardLayout.show(mainCardPanel, "TAP_STUDENT_CARD"));

        JButton guestBtn = new RoundedButton("I am not a Student");
        guestBtn.setFont(new Font("Arial", Font.BOLD, 22));
        guestBtn.setBackground(new Color(230, 126, 34));
        guestBtn.setForeground(Color.WHITE);
        guestBtn.setPreferredSize(new Dimension(380, 65));
        guestBtn.setOpaque(true);
        guestBtn.setBorderPainted(false);
        guestBtn.addActionListener(e -> {
            currentStudent = new Student("GUEST", 0);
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

    // ============================================
    // 2. Tap / Swipe Student Card
    // ============================================
    private JPanel createTapStudentCardPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(15, 15, 15, 15);

        JLabel title = new JLabel("Student Verification");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(0, 51, 102));

        JLabel iconLabel = new JLabel("", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        iconLabel.setPreferredSize(new Dimension(300, 180));
        File studentIconFile = new File("images/Studentcard.jpg");
        if (studentIconFile.exists()) {
            ImageIcon icon = new ImageIcon(studentIconFile.getAbsolutePath());
            Image img = icon.getImage().getScaledInstance(280, 170, Image.SCALE_SMOOTH);
            iconLabel.setIcon(new ImageIcon(img));
        } else {
            iconLabel.setText("[ Student Card Icon ]");
            iconLabel.setOpaque(true);
            iconLabel.setBackground(new Color(240, 248, 255));
            iconLabel.setBorder(BorderFactory.createDashedBorder(new Color(0, 122, 204), 3, 5));
        }

        JLabel instruction = new JLabel("Please tap or swipe your student card", SwingConstants.CENTER);
        instruction.setFont(new Font("Arial", Font.PLAIN, 20));

        JButton tapBtn = new RoundedButton("Tap / Swipe Student Card");
        tapBtn.setFont(new Font("Arial", Font.BOLD, 20));
        tapBtn.setBackground(new Color(0, 122, 204));
        tapBtn.setForeground(Color.WHITE);
        tapBtn.setPreferredSize(new Dimension(360, 60));
        tapBtn.setOpaque(true);
        tapBtn.setBorderPainted(false);
        tapBtn.addActionListener(e -> {
            // Simulate card read
            currentStudent = new Student("S" + (10000000 + (int)(Math.random() * 90000000)), 50.00);
            studentInfoLabel.setText("Student Info: " + currentStudent.getStudentId() + " | Meal Plan Balance: $" + String.format("%.2f", currentStudent.getBalance()));
            cardLayout.show(mainCardPanel, "ORDER");
        });

        JButton backBtn = new RoundedButton("Back");
        backBtn.setFont(new Font("Arial", Font.PLAIN, 16));
        backBtn.addActionListener(e -> cardLayout.show(mainCardPanel, "IDENTITY_SELECT"));

        panel.add(title, gbc);
        panel.add(iconLabel, gbc);
        panel.add(instruction, gbc);
        panel.add(tapBtn, gbc);
        panel.add(backBtn, gbc);

        return panel;
    }

    private MenuScreen menuScreen;

    // ============================================
    // 3. Order Panel (Menu only, no live cart)
    // ============================================
    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        studentInfoLabel = new JLabel("Student Info...");
        studentInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        topPanel.add(studentInfoLabel);
        panel.add(topPanel, BorderLayout.NORTH);

        // Center: Classmate's MenuScreen (tabbed menu with images)
        menuScreen = new MenuScreen();
        menuScreen.setAddListener(e -> {
            String cmd = e.getActionCommand();
            String[] parts = cmd.split("\\|");
            String name = parts[0];
            double price = Double.parseDouble(parts[1]);
            boolean isDrink = Boolean.parseBoolean(parts[2]);
            String itemId = "MENU-" + name.toUpperCase().replace(" ", "_");
            addItem(isDrink ? new DrinkItem(itemId, name, price, "Standard") : new FoodItem(itemId, name, price));
            updateMenuScreenCartSummary();
        });
        menuScreen.setCartListener(e -> {
            if ("SYNC".equals(e.getActionCommand())) {
                String[] keys = {"Burger", "Chicken Sandwich", "Chicken Taco", "Beef Tacos", "Shirley Temple", "Watermelon Lemonade"};
                for (String key : keys) {
                    int menuQty = menuScreen.getQty(key);
                    String itemId = "MENU-" + key.toUpperCase().replace(" ", "_");
                    MenuItem existing = getCartItemById(itemId);
                    if (existing != null && menuQty == 0) {
                        currentOrder.removeItem(itemId);
                    } else if (existing != null && menuQty > 0) {
                        currentOrder.editItemQuantity(itemId, menuQty);
                    }
                }
                updateMenuScreenCartSummary();
                return;
            }
            if (currentOrder.getCartItems().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Your cart is empty!", "Cart", JOptionPane.INFORMATION_MESSAGE);
            } else {
                refreshCartCards();
                cardLayout.show(mainCardPanel, "REVIEW_ORDER");
            }
        });
        panel.add(menuScreen, BorderLayout.CENTER);

        return panel;
    }

    private void updateMenuScreenCartSummary() {
        if (menuScreen != null) {
            int totalItems = currentOrder.getCartItems().stream().mapToInt(MenuItem::getQuantity).sum();
            menuScreen.updateCartSummary(totalItems, currentOrder.calculateGrandTotal());
        }
    }

    // ============================================
    // 4. Review Order Panel (Cart details)
    // ============================================
    private JPanel createReviewOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 248, 250));

        JLabel title = new JLabel("Review Your Order");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBorder(new EmptyBorder(10, 0, 10, 0));
        panel.add(title, BorderLayout.NORTH);

        cartCardsPanel = new JPanel();
        cartCardsPanel.setLayout(new BoxLayout(cartCardsPanel, BoxLayout.Y_AXIS));
        cartCardsPanel.setBackground(new Color(245, 248, 250));
        cartCardsPanel.setBorder(new EmptyBorder(5, 12, 5, 12));

        JScrollPane scrollPane = new JScrollPane(cartCardsPanel);
        scrollPane.setBackground(new Color(245, 248, 250));
        scrollPane.getViewport().setBackground(new Color(245, 248, 250));
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(245, 248, 250));
        bottomPanel.setBorder(new EmptyBorder(10, 12, 10, 12));

        JButton backToMenuBtn = new RoundedButton("Back to Menu");
        backToMenuBtn.setFont(new Font("Arial", Font.BOLD, 14));
        backToMenuBtn.setBackground(new Color(21, 165, 171));
        backToMenuBtn.setForeground(Color.WHITE);
        backToMenuBtn.addActionListener(e -> cardLayout.show(mainCardPanel, "ORDER"));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        totalLabel = new JLabel("Grand Total: $0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        JButton proceedBtn = new RoundedButton("Proceed to Payment");
        proceedBtn.setFont(new Font("Arial", Font.BOLD, 16));
        proceedBtn.setBackground(new Color(39, 174, 96));
        proceedBtn.setForeground(Color.WHITE);
        proceedBtn.setOpaque(true);
        proceedBtn.setBorderPainted(false);
        proceedBtn.addActionListener(e -> {
            paymentTotalLabel.setText("Total Amount Due: $" + String.format("%.2f", currentOrder.calculateGrandTotal()));
            boolean isGuest = currentStudent.getStudentId().equals("GUEST");
            mealPlanBtn.setVisible(!isGuest);
            creditCardBtn.setVisible(isGuest);
            if (!isGuest) creditCardBtn.setVisible(false);
            cardLayout.show(mainCardPanel, "PAYMENT");
        });
        rightPanel.add(totalLabel);
        rightPanel.add(proceedBtn);

        bottomPanel.add(backToMenuBtn, BorderLayout.WEST);
        bottomPanel.add(rightPanel, BorderLayout.EAST);

        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshCartCards() {
        cartCardsPanel.removeAll();

        for (MenuItem item : currentOrder.getCartItems()) {
            cartCardsPanel.add(buildCartItemCard(item));
            cartCardsPanel.add(Box.createVerticalStrut(8));
        }

        if (currentOrder.getCartItems().isEmpty()) {
            JLabel emptyLabel = new JLabel("Your cart is empty", SwingConstants.CENTER);
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 18));
            emptyLabel.setForeground(Color.GRAY);
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            cartCardsPanel.add(Box.createVerticalStrut(60));
            cartCardsPanel.add(emptyLabel);
        }

        if (totalLabel != null) {
            totalLabel.setText(String.format("Grand Total: $%.2f", currentOrder.calculateGrandTotal()));
        }
        updateMenuScreenCartSummary();
        syncMenuScreenQuantities();

        cartCardsPanel.revalidate();
        cartCardsPanel.repaint();
    }

    private String getItemImagePath(MenuItem item) {
        String name = item.getName().toLowerCase();
        if (name.contains("burger")) return "images/burger.jpeg";
        if (name.contains("chicken") && name.contains("sandwich")) return "images/chickenSandwich.jpeg";
        if (name.contains("chicken") && name.contains("taco")) return "images/chickenTaco.jpeg";
        if (name.contains("beef") && name.contains("taco")) return "images/beefTaco.jpeg";
        if (name.contains("beef")) return "images/burger.jpeg";
        if (name.contains("shirley")) return "images/shirleyTemple.jpeg";
        if (name.contains("water") || name.contains("lemonade")) return "images/waterLemonade.jpeg";
        return "images/burger.jpeg";
    }

    private JPanel buildCartItemCard(MenuItem item) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(12, 0), 16, new Color(210, 220, 230), 1);
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        card.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel imgPanel = new JPanel(new BorderLayout());
        imgPanel.setOpaque(false);
        imgPanel.setPreferredSize(new Dimension(90, 90));

        JLabel imgLabel = new JLabel("", SwingConstants.CENTER);
        imgLabel.setPreferredSize(new Dimension(80, 80));
        imgLabel.setOpaque(true);
        imgLabel.setBackground(new Color(235, 240, 245));
        imgLabel.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 220), 1, true));

        File imgFile = new File(getItemImagePath(item));
        if (imgFile.exists()) {
            try {
                ImageIcon icon = new ImageIcon(imgFile.getAbsolutePath());
                if (icon.getIconWidth() > 1) {
                    Image img = icon.getImage().getScaledInstance(80, 75, Image.SCALE_SMOOTH);
                    imgLabel.setIcon(new ImageIcon(img));
                }
            } catch (Exception ex) {
                imgLabel.setText("IMG");
            }
        } else {
            imgLabel.setText("IMG");
        }
        imgPanel.add(imgLabel, BorderLayout.CENTER);
        card.add(imgPanel, BorderLayout.WEST);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(4, 4, 4, 8));

        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setFont(new Font("Franklin Gothic Medium", Font.BOLD, 18));
        nameLabel.setForeground(new Color(30, 30, 30));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(nameLabel);

        if (item.getCustomizations() != null && !item.getCustomizations().isEmpty()) {
            JLabel descLabel = new JLabel(item.getCustomizations());
            descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            descLabel.setForeground(Color.GRAY);
            descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            centerPanel.add(descLabel);
        }

        JLabel priceLabel = new JLabel(String.format("$%.2f each", item.getBasePrice()));
        priceLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        priceLabel.setForeground(new Color(0, 120, 80));
        priceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(priceLabel);

        card.add(centerPanel, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setOpaque(false);
        rightPanel.setBorder(new EmptyBorder(8, 4, 8, 4));
        rightPanel.setPreferredSize(new Dimension(150, 100));

        rightPanel.add(Box.createVerticalStrut(4));

        JLabel itemTotalLabel = new JLabel(String.format("$%.2f", item.calculateItemTotal()), SwingConstants.CENTER);
        itemTotalLabel.setFont(new Font("Franklin Gothic Medium", Font.BOLD, 16));
        itemTotalLabel.setForeground(new Color(30, 30, 30));
        itemTotalLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        rightPanel.add(itemTotalLabel);

        rightPanel.add(Box.createVerticalStrut(8));

        JPanel stepperRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 0));
        stepperRow.setOpaque(false);
        stepperRow.setMaximumSize(new Dimension(140, 32));
        stepperRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton minusBtn = new RoundedButton("-", 10);
        minusBtn.setFont(new Font("Arial", Font.BOLD, 16));
        minusBtn.setBackground(new Color(220, 60, 60));
        minusBtn.setForeground(Color.WHITE);
        minusBtn.setPreferredSize(new Dimension(32, 30));
        minusBtn.addActionListener(e -> {
            if (item.getQuantity() <= 1) {
                currentOrder.removeItem(item.getItemId());
            } else {
                currentOrder.editItemQuantity(item.getItemId(), item.getQuantity() - 1);
            }
            refreshCartCards();
        });
        stepperRow.add(minusBtn);

        JLabel qtyLabel = new JLabel(String.valueOf(item.getQuantity()), SwingConstants.CENTER);
        qtyLabel.setFont(new Font("Franklin Gothic Medium", Font.BOLD, 18));
        qtyLabel.setForeground(new Color(21, 165, 171));
        qtyLabel.setPreferredSize(new Dimension(36, 30));
        stepperRow.add(qtyLabel);

        JButton plusBtn = new RoundedButton("+", 10);
        plusBtn.setFont(new Font("Arial", Font.BOLD, 16));
        plusBtn.setBackground(new Color(21, 165, 171));
        plusBtn.setForeground(Color.WHITE);
        plusBtn.setPreferredSize(new Dimension(32, 30));
        plusBtn.addActionListener(e -> {
            currentOrder.editItemQuantity(item.getItemId(), item.getQuantity() + 1);
            refreshCartCards();
        });
        stepperRow.add(plusBtn);

        rightPanel.add(stepperRow);

        card.add(rightPanel, BorderLayout.EAST);

        return card;
    }

    // ============================================
    // 5. Payment Panel
    // ============================================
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

        insufficientWarningLabel = new JLabel(" ");
        insufficientWarningLabel.setFont(new Font("Arial", Font.BOLD, 14));
        insufficientWarningLabel.setForeground(new Color(200, 60, 20));
        insufficientWarningLabel.setHorizontalAlignment(SwingConstants.CENTER);

        mealPlanBtn = new RoundedButton("Pay with Meal Plan");
        mealPlanBtn.setFont(new Font("Arial", Font.BOLD, 18));
        mealPlanBtn.setBackground(new Color(39, 174, 96));
        mealPlanBtn.setForeground(Color.WHITE);
        mealPlanBtn.setPreferredSize(new Dimension(300, 55));
        mealPlanBtn.setOpaque(true);
        mealPlanBtn.setBorderPainted(false);

        creditCardBtn = new RoundedButton("Pay with Credit Card");
        creditCardBtn.setFont(new Font("Arial", Font.BOLD, 18));
        creditCardBtn.setBackground(new Color(142, 68, 173));
        creditCardBtn.setForeground(Color.WHITE);
        creditCardBtn.setPreferredSize(new Dimension(300, 55));
        creditCardBtn.setOpaque(true);
        creditCardBtn.setBorderPainted(false);
        creditCardBtn.setVisible(false);

        JButton backBtn = new RoundedButton("Back to Review Order");
        backBtn.setFont(new Font("Arial", Font.PLAIN, 16));
        backBtn.addActionListener(e -> {
            insufficientWarningLabel.setText(" ");
            cardLayout.show(mainCardPanel, "REVIEW_ORDER");
        });

        mealPlanBtn.addActionListener(e -> {
            double total = currentOrder.calculateGrandTotal();
            double balance = currentStudent.getBalance();

            if (balance >= total) {
                Payment payment = new MealPlanPayment(total);
                boolean success = payment.processTransaction(currentStudent);
                if (success) {
                    currentOrder.setPaymentDetails(total, 0);
                    finalizeCheckout();
                }
            } else {
                mealPlanDeducted = balance;
                remainingAmount = total - mealPlanDeducted;

                insufficientWarningLabel.setText("<html>Insufficient Meal Plan Balance!<br>$"
                    + String.format("%.2f", mealPlanDeducted)
                    + " deducted from Meal Plan. Remaining $" + String.format("%.2f", remainingAmount)
                    + " will be charged to Credit Card.</html>");

                mealPlanBtn.setVisible(false);
                creditCardBtn.setVisible(true);
            }
        });

        creditCardBtn.addActionListener(e -> {
            double amount = (remainingAmount > 0) ? remainingAmount : currentOrder.calculateGrandTotal();
            creditCardAmountLabel.setText("Amount to charge: $" + String.format("%.2f", amount));
            cardLayout.show(mainCardPanel, "TAP_CREDIT_CARD");
        });

        panel.add(title, gbc);
        panel.add(paymentTotalLabel, gbc);
        panel.add(insufficientWarningLabel, gbc);
        panel.add(mealPlanBtn, gbc);
        panel.add(creditCardBtn, gbc);
        panel.add(backBtn, gbc);

        return panel;
    }

    // ============================================
    // 6. Tap / Swipe Credit Card
    // ============================================
    private JPanel createTapCreditCardPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(15, 15, 15, 15);

        JLabel title = new JLabel("Credit Card Payment");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(142, 68, 173));

        JLabel iconLabel = new JLabel("", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        iconLabel.setPreferredSize(new Dimension(300, 180));
        File creditIconFile = new File("images/creditcard.jpg");
        if (creditIconFile.exists()) {
            ImageIcon icon = new ImageIcon(creditIconFile.getAbsolutePath());
            Image img = icon.getImage().getScaledInstance(280, 170, Image.SCALE_SMOOTH);
            iconLabel.setIcon(new ImageIcon(img));
        } else {
            iconLabel.setText("[ Credit Card Icon ]");
            iconLabel.setOpaque(true);
            iconLabel.setBackground(new Color(250, 240, 255));
            iconLabel.setBorder(BorderFactory.createDashedBorder(new Color(142, 68, 173), 3, 5));
        }

        JLabel instruction = new JLabel("Please tap or swipe your credit card", SwingConstants.CENTER);
        instruction.setFont(new Font("Arial", Font.PLAIN, 20));

        creditCardAmountLabel = new JLabel("Amount to charge: $0.00", SwingConstants.CENTER);
        creditCardAmountLabel.setFont(new Font("Arial", Font.BOLD, 18));
        creditCardAmountLabel.setForeground(Color.RED);

        JButton tapBtn = new RoundedButton("Tap / Swipe Credit Card");
        tapBtn.setFont(new Font("Arial", Font.BOLD, 20));
        tapBtn.setBackground(new Color(142, 68, 173));
        tapBtn.setForeground(Color.WHITE);
        tapBtn.setPreferredSize(new Dimension(360, 60));
        tapBtn.setOpaque(true);
        tapBtn.setBorderPainted(false);
        tapBtn.addActionListener(e -> {
            double amount;
            if (remainingAmount > 0) {
                currentStudent.deductAllBalance();
                amount = remainingAmount;
            } else {
                amount = currentOrder.calculateGrandTotal();
            }
            Payment payment = new CreditCardPayment(amount);
            boolean success = payment.processTransaction(currentStudent);
            if (success) {
                if (remainingAmount > 0) {
                    currentOrder.setPaymentDetails(mealPlanDeducted, remainingAmount);
                } else {
                    currentOrder.setPaymentDetails(0, amount);
                }
                finalizeCheckout();
            }
        });

        JButton backBtn = new RoundedButton("Back to Payment");
        backBtn.setFont(new Font("Arial", Font.PLAIN, 16));
        backBtn.addActionListener(e -> cardLayout.show(mainCardPanel, "PAYMENT"));

        panel.add(title, gbc);
        panel.add(iconLabel, gbc);
        panel.add(instruction, gbc);
        panel.add(creditCardAmountLabel, gbc);
        panel.add(tapBtn, gbc);
        panel.add(backBtn, gbc);

        return panel;
    }

    // ============================================
    // 7. Receipt Panel
    // ============================================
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
        JButton newOrderBtn = new RoundedButton("Start New Order");
        newOrderBtn.setFont(new Font("Arial", Font.BOLD, 18));
        newOrderBtn.addActionListener(e -> resetOrder());
        bottomPanel.add(newOrderBtn);

        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    // ============================================
    // Helper methods
    // ============================================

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
    }

    private MenuItem getCartItemById(String itemId) {
        for (MenuItem item : currentOrder.getCartItems()) {
            if (item.getItemId().equals(itemId)) return item;
        }
        return null;
    }

    private void syncMenuScreenQuantities() {
        if (menuScreen == null) return;
        java.util.Map<String, Integer> qtyMap = new java.util.HashMap<>();
        for (MenuItem item : currentOrder.getCartItems()) {
            qtyMap.put(item.getName(), item.getQuantity());
        }
        String[] keys = {"Burger", "Chicken Sandwich", "Chicken Taco", "Beef Tacos", "Shirley Temple", "Watermelon Lemonade"};
        for (String key : keys) {
            menuScreen.setItemQty(key, qtyMap.getOrDefault(key, 0));
        }
    }

    private void finalizeCheckout() {
        currentOrder.setStatus("Paid - Preparing");
        OrderManager.addOrder(currentOrder);

        receiptArea.setText(currentOrder.generateReceipt(currentStudent));
        cardLayout.show(mainCardPanel, "RECEIPT");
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