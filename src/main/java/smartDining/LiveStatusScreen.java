package smartDining;

/**
 * @author Chiungyun
 */

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class LiveStatusScreen extends JFrame {

    // ── Colours ───────────────────────────────────────────────────────────────
    private static final Color BG          = new Color(250, 248, 243);
    private static final Color TITLE_COLOR = new Color(139, 110, 40);

    private static final Color PREP_BG     = new Color(251, 228, 228);
    private static final Color PREP_BADGE  = new Color(188, 60, 60);
    private static final Color PREP_TEXT   = new Color(150, 40, 40);

    private static final Color READY_BG    = new Color(224, 237, 224);
    private static final Color READY_BADGE = new Color(70, 120, 70);
    private static final Color READY_TEXT  = new Color(55, 100, 55);

    // ── Panels that hold the order-number list for each column ────────────────
    private JPanel prepListPanel;
    private JPanel readyListPanel;

    public LiveStatusScreen() {
        super("Dining Hall Live Status Screen");
        setSize(820, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(30, 30, 20, 30));

        // TITLE
        JLabel title = new JLabel("LIVE ORDER STATUS", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(TITLE_COLOR);
        title.setBorder(new EmptyBorder(0, 0, 20, 0));
        root.add(title, BorderLayout.NORTH);

        // TWO CARDS
        JPanel cardsPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        cardsPanel.setOpaque(false);

        // Left: PREPARING
        JPanel prepCard = buildCard("PREPARING",
                PREP_BG, PREP_BADGE, PREP_TEXT, "images/icon_preparing.png");
        prepListPanel = (JPanel) prepCard.getClientProperty("listPanel");
        cardsPanel.add(prepCard);

        // Right: READY FOR PICKUP
        JPanel readyCard = buildCard("READY FOR PICKUP",
                READY_BG, READY_BADGE, READY_TEXT, "images/icon_ready.png");
        readyListPanel = (JPanel) readyCard.getClientProperty("listPanel");
        cardsPanel.add(readyCard);

        root.add(cardsPanel, BorderLayout.CENTER);

        // LEGEND
        JPanel legend = buildLegend();
        legend.setBorder(new EmptyBorder(16, 0, 0, 0));
        root.add(legend, BorderLayout.SOUTH);

        setContentPane(root);

        OrderManager.addUpdateListener(this::refreshDisplay);
        refreshDisplay();
    }

    // ── Card builder ──────────────────────────────────────────────────────────
    private JPanel buildCard(String badgeText, Color bg, Color badgeColor,
                             Color textColor, String iconPath) {

        // Rounded card
        JPanel card = new JPanel(new BorderLayout(0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.dispose();
            }
            @Override public boolean isOpaque() { return false; }
        };
        card.setBackground(bg);
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        // Badge row: icon + pill  (centred)
        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 4));
        badgeRow.setOpaque(false);

        JLabel iconLabel = new JLabel();
        java.io.File iconFile = new java.io.File(iconPath);
        if (iconFile.exists()) {
            ImageIcon raw = new ImageIcon(iconFile.getAbsolutePath());
            Image scaled = raw.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH);
            iconLabel.setIcon(new ImageIcon(scaled));
        }
        badgeRow.add(iconLabel);

        JLabel pill = new JLabel(badgeText, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(badgeColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        pill.setFont(new Font("Arial", Font.BOLD, 15));
        pill.setForeground(Color.WHITE);
        pill.setBorder(new EmptyBorder(6, 18, 6, 18));
        badgeRow.add(pill);

        card.add(badgeRow, BorderLayout.NORTH);

        // Scrollable list panel – order numbers centred
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);
        listPanel.setBorder(new EmptyBorder(10, 6, 10, 6));

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        card.add(scroll, BorderLayout.CENTER);

        // Store the listPanel so refreshDisplay() can populate it
        card.putClientProperty("listPanel", listPanel);

        return card;
    }

    // ── Legend ────────────────────────────────────────────────────────────────
    private JPanel buildLegend() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 28, 0));
        p.setOpaque(false);
        p.add(legendItem(PREP_TEXT,  "IN PROGRESS"));
        p.add(legendItem(READY_BADGE, "READY"));
        return p;
    }

    private JPanel legendItem(Color dotColor, String text) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.setOpaque(false);

        JLabel dot = new JLabel("\u25CF");
        dot.setFont(new Font("Arial", Font.PLAIN, 30));  // 30px
        dot.setForeground(dotColor);
        dot.setAlignmentY(Component.CENTER_ALIGNMENT);

        JLabel lbl = new JLabel(" " + text);
        lbl.setFont(new Font("Arial", Font.BOLD, 14));
        lbl.setForeground(dotColor);
        lbl.setAlignmentY(Component.CENTER_ALIGNMENT);

        p.add(dot);
        p.add(lbl);
        return p;
    }

    // ── Refresh: rebuild both list panels from OrderManager ───────────────────
    private void refreshDisplay() {
        prepListPanel.removeAll();
        readyListPanel.removeAll();

        for (Order order : OrderManager.getActiveOrders()) {
            String status = order.getStatus();
            if ("Paid - Preparing".equals(status)) {
                prepListPanel.add(makeOrderRow(order, PREP_TEXT));
            } else if ("Ready for Pickup".equals(status)) {
                readyListPanel.add(makeOrderRow(order, READY_TEXT));
            }
        }

        revalidate();
        repaint();
    }

    // One order-number row inside a card
    private JPanel makeOrderRow(Order order, Color color) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setOpaque(false);
        row.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel orderLabel = new JLabel(order.getOrderNo(), SwingConstants.CENTER);
        orderLabel.setFont(new Font("Arial", Font.BOLD, 46));
        orderLabel.setForeground(color);
        orderLabel.setBorder(new EmptyBorder(8, 0, 0, 0));
        orderLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        orderLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, orderLabel.getPreferredSize().height + 10));
        row.add(orderLabel);

        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
        String estReady = order.getOrderTime().plusMinutes(order.getEstimatedPrepMinutes()).format(timeFmt);

        JLabel timeLabel = new JLabel("Est. Ready: " + estReady, SwingConstants.CENTER);
        timeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        timeLabel.setForeground(color);
        timeLabel.setBorder(new EmptyBorder(0, 0, 8, 0));
        timeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        row.add(timeLabel);

        return row;
    }
}
