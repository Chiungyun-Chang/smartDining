package smartDining;

/**
 * @author Chiungyun
 */

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class KitchenGUI extends JFrame {
    private static final Color BG = new Color(245, 248, 250);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color HEADER_COLOR = new Color(21, 165, 171);
    private static final Color PREP_COLOR = new Color(188, 60, 60);
    private static final Color READY_COLOR = new Color(70, 120, 70);
    private static final Color COMPLETE_COLOR = new Color(120, 120, 120);
    private static final Color TIME_BLUE = new Color(30, 90, 160);
    private static final Color TIME_ORANGE = new Color(200, 120, 20);

    private static final Font HEADER_FONT = new Font("Franklin Gothic Medium", Font.BOLD, 22);
    private static final Font ORDER_NO_FONT = new Font("Franklin Gothic Medium", Font.BOLD, 20);
    private static final Font ITEM_FONT = new Font("Franklin Gothic Medium", Font.PLAIN, 15);
    private static final Font TIME_LABEL_FONT = new Font("Franklin Gothic Medium", Font.BOLD, 12);
    private static final Font TIME_FONT = new Font("Franklin Gothic Medium", Font.BOLD, 14);
    private static final Font STATUS_FONT = new Font("Franklin Gothic Medium", Font.BOLD, 13);

    private JPanel cardsPanel;
    private JLabel promoBannerLabel;
    private int currentPromoIndex = 0;
    private String[] promoImages = {"images/promo_burger.png", "images/promo_pizza.png", "images/promo_salad.png"};

    public KitchenGUI() {
        super("Back of House - Kitchen Processing");
        setSize(900, 750);
        setLayout(new BorderLayout());
        setBackground(BG);

        promoBannerLabel = new JLabel() {
            @Override
            public void setBounds(int x, int y, int width, int height) {
                super.setBounds(x, y, width, height);
                refreshPromoImage();
            }
        };
        promoBannerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        promoBannerLabel.setPreferredSize(new Dimension(900, 200));
        refreshPromoImage();

        Timer promoTimer = new Timer(3000, e -> {
            currentPromoIndex = (currentPromoIndex + 1) % promoImages.length;
            refreshPromoImage();
        });
        promoTimer.start();

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(HEADER_COLOR);
        headerPanel.setPreferredSize(new Dimension(0, 48));
        headerPanel.setBorder(new EmptyBorder(8, 20, 8, 20));

        JLabel header = new JLabel("KITCHEN ORDER QUEUE", SwingConstants.LEFT);
        header.setFont(HEADER_FONT);
        header.setForeground(Color.WHITE);
        headerPanel.add(header, BorderLayout.WEST);

        JPanel topWrapper = new JPanel(new BorderLayout());
        topWrapper.setOpaque(false);
        topWrapper.add(promoBannerLabel, BorderLayout.NORTH);
        topWrapper.add(headerPanel, BorderLayout.SOUTH);
        add(topWrapper, BorderLayout.NORTH);

        cardsPanel = new JPanel();
        cardsPanel.setLayout(new BoxLayout(cardsPanel, BoxLayout.Y_AXIS));
        cardsPanel.setBackground(BG);
        cardsPanel.setBorder(new EmptyBorder(10, 12, 10, 12));

        JScrollPane scrollPane = new JScrollPane(cardsPanel);
        scrollPane.setBackground(BG);
        scrollPane.getViewport().setBackground(BG);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        OrderManager.addUpdateListener(this::refreshCards);
        refreshCards();
    }

    private void refreshCards() {
        cardsPanel.removeAll();

        List<Order> active = OrderManager.getActiveOrders();
        for (Order order : active) {
            if (!order.getStatus().equals("Completed")) {
                cardsPanel.add(buildOrderCard(order));
                cardsPanel.add(Box.createVerticalStrut(8));
            }
        }

        if (active.stream().filter(o -> !o.getStatus().equals("Completed")).count() == 0) {
            JLabel emptyLabel = new JLabel("No pending orders", SwingConstants.CENTER);
            emptyLabel.setFont(new Font("Franklin Gothic Medium", Font.PLAIN, 18));
            emptyLabel.setForeground(Color.GRAY);
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            cardsPanel.add(Box.createVerticalStrut(80));
            cardsPanel.add(emptyLabel);
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel buildOrderCard(Order order) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(12, 0), 16, new Color(210, 220, 230), 1);
        card.setBackground(CARD_BG);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        card.setPreferredSize(new Dimension(0, 180));
        card.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel imgPanel = new JPanel(new BorderLayout());
        imgPanel.setOpaque(false);

        JLabel imgLabel = new JLabel("", SwingConstants.CENTER);
        imgLabel.setOpaque(false);

        File imgFile = new File(order.getFirstFoodItemImage());
        if (imgFile.exists()) {
            try {
                ImageIcon icon = new ImageIcon(imgFile.getAbsolutePath());
                if (icon.getIconWidth() > 1) {
                    int origW = icon.getIconWidth();
                    int origH = icon.getIconHeight();
                    int targetH = 100;
                    int targetW = (int) ((double) origW / origH * targetH);
                    Image img = icon.getImage().getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH);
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
        centerPanel.setBorder(new EmptyBorder(2, 4, 2, 8));

        JLabel orderNoLabel = new JLabel("Order #" + order.getOrderNo());
        orderNoLabel.setFont(ORDER_NO_FONT);
        orderNoLabel.setForeground(new Color(30, 30, 30));
        orderNoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(orderNoLabel);

        StringBuilder itemsText = new StringBuilder();
        for (MenuItem item : order.getCartItems()) {
            if (itemsText.length() > 0) itemsText.append("  |  ");
            itemsText.append(item.getQuantity()).append("x ").append(item.getName());
        }
        JTextArea itemsLabel = new JTextArea(itemsText.toString());
        itemsLabel.setFont(ITEM_FONT);
        itemsLabel.setForeground(new Color(80, 80, 80));
        itemsLabel.setLineWrap(true);
        itemsLabel.setWrapStyleWord(true);
        itemsLabel.setOpaque(false);
        itemsLabel.setEditable(false);
        itemsLabel.setFocusable(false);
        itemsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(itemsLabel);

        centerPanel.add(Box.createVerticalStrut(6));

        JPanel timeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        timeRow.setOpaque(false);
        timeRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("h:mm a", java.util.Locale.ENGLISH);

        JPanel orderTimePanel = new JPanel(new BorderLayout(2, 0));
        orderTimePanel.setOpaque(false);
        JLabel orderTimeLabel = new JLabel("Order Time:");
        orderTimeLabel.setFont(TIME_LABEL_FONT);
        orderTimeLabel.setForeground(new Color(100, 100, 100));
        JLabel orderTimeValue = new JLabel(order.getOrderTime().format(timeFmt));
        orderTimeValue.setFont(TIME_FONT);
        orderTimeValue.setForeground(TIME_ORANGE);
        orderTimePanel.add(orderTimeLabel, BorderLayout.NORTH);
        orderTimePanel.add(orderTimeValue, BorderLayout.CENTER);
        timeRow.add(orderTimePanel);

        JPanel readyPanel = new JPanel(new BorderLayout(2, 0));
        readyPanel.setOpaque(false);
        JLabel readyLabel = new JLabel("Est. Ready Time:");
        readyLabel.setFont(TIME_LABEL_FONT);
        readyLabel.setForeground(new Color(100, 100, 100));
        JLabel readyValue = new JLabel(order.getOrderTime().plusMinutes(order.getEstimatedPrepMinutes()).format(timeFmt));
        readyValue.setFont(TIME_FONT);
        readyValue.setForeground(TIME_BLUE);
        readyPanel.add(readyLabel, BorderLayout.NORTH);
        readyPanel.add(readyValue, BorderLayout.CENTER);
        timeRow.add(readyPanel);

        centerPanel.add(timeRow);

        card.add(centerPanel, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setOpaque(false);
        rightPanel.setBorder(new EmptyBorder(4, 0, 4, 4));
        rightPanel.setMinimumSize(new Dimension(150, 120));

        rightPanel.add(Box.createVerticalStrut(2));

        JLabel statusBadge = buildStatusBadge(order.getStatus());
        statusBadge.setAlignmentX(Component.CENTER_ALIGNMENT);
        rightPanel.add(statusBadge);

        rightPanel.add(Box.createVerticalStrut(8));

        JButton markReadyBtn = new RoundedButton("Mark Ready", 12);
        markReadyBtn.setFont(new Font("Franklin Gothic Medium", Font.BOLD, 12));
        markReadyBtn.setBackground(new Color(70, 120, 70));
        markReadyBtn.setForeground(Color.WHITE);
        markReadyBtn.setMaximumSize(new Dimension(140, 32));
        markReadyBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        markReadyBtn.addActionListener(e -> {
            OrderManager.updateOrderStatus(order, "Ready for Pickup");
        });
        rightPanel.add(markReadyBtn);

        rightPanel.add(Box.createVerticalStrut(4));

        JButton completeBtn = new RoundedButton("Order Picked Up", 12);
        completeBtn.setFont(new Font("Franklin Gothic Medium", Font.BOLD, 12));
        completeBtn.setBackground(Color.BLACK);
        completeBtn.setForeground(Color.WHITE);
        completeBtn.setMaximumSize(new Dimension(140, 32));
        completeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        completeBtn.addActionListener(e -> {
            OrderManager.updateOrderStatus(order, "Completed");
        });
        rightPanel.add(completeBtn);

        card.add(rightPanel, BorderLayout.EAST);

        return card;
    }

    private JLabel buildStatusBadge(String status) {
        String displayText;
        Color bgColor;
        Color fgColor;

        switch (status) {
            case "Paid - Preparing":
                displayText = "PREPARING";
                bgColor = new Color(251, 228, 228);
                fgColor = PREP_COLOR;
                break;
            case "Ready for Pickup":
                displayText = "READY";
                bgColor = new Color(224, 237, 224);
                fgColor = READY_COLOR;
                break;
            default:
                displayText = status.toUpperCase();
                bgColor = new Color(230, 230, 230);
                fgColor = COMPLETE_COLOR;
                break;
        }

        JLabel badge = new JLabel(displayText, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        badge.setFont(STATUS_FONT);
        badge.setForeground(fgColor);
        badge.setBorder(new EmptyBorder(5, 14, 5, 14));
        badge.setMaximumSize(new Dimension(130, 28));
        return badge;
    }

    private void refreshPromoImage() {
        File imgFile = new File(promoImages[currentPromoIndex]);
        int w = promoBannerLabel.getWidth() > 0 ? promoBannerLabel.getWidth() : 900;
        int h = promoBannerLabel.getHeight() > 0 ? promoBannerLabel.getHeight() : 200;
        if (imgFile.exists()) {
            ImageIcon icon = new ImageIcon(imgFile.getAbsolutePath());
            Image img = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            promoBannerLabel.setIcon(new ImageIcon(img));
            promoBannerLabel.setText("");
        } else {
            promoBannerLabel.setText("--- PROMOTION BANNER " + (currentPromoIndex + 1) + " ---");
            promoBannerLabel.setOpaque(true);
            promoBannerLabel.setBackground(new Color(255, 200, 200));
        }
    }
}
