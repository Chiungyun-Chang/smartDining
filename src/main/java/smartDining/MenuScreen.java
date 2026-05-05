package smartDining;

/**
 * @author Chiungyun
 */

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

public class MenuScreen extends JPanel {

    private ActionListener addListener;
    private ActionListener cartListener;

    private JLabel cartSummaryLabel;
    private JTabbedPane tabbedPane;
    private final Map<String, Integer> cartQuantities = new LinkedHashMap<>();
    private final Map<String, JPanel> stepperPanels = new LinkedHashMap<>();
    private final Map<String, JLabel> stepperLabels = new LinkedHashMap<>();

    private static final Color TEAL = new Color(21, 165, 171);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color PANEL_BG = new Color(245, 248, 250);
    private static final Color PRICE_GREEN = new Color(0, 120, 80);
    private static final Font TITLE_FONT = new Font("Franklin Gothic Medium", Font.BOLD, 22);
    private static final Font PRICE_FONT = new Font("Franklin Gothic Medium", Font.BOLD, 18);
    private static final Font DESC_FONT = new Font("Franklin Gothic Medium", Font.PLAIN, 14);
    private static final Font TAB_FONT = new Font("Franklin Gothic Medium", Font.BOLD, 20);
    private static final Font STEPPER_NUM_FONT = new Font("Franklin Gothic Medium", Font.BOLD, 20);
    private static final Font STEPPER_BTN_FONT = new Font("Franklin Gothic Medium", Font.BOLD, 20);
    private static final Font SUMMARY_FONT = new Font("Franklin Gothic Medium", Font.BOLD, 16);

    public MenuScreen() {
        setLayout(new BorderLayout());
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildMenuTabs(), BorderLayout.CENTER);
        add(buildCartSummaryBar(), BorderLayout.SOUTH);
    }

    public void setAddListener(ActionListener l) { this.addListener = l; }
    public void setCartListener(ActionListener l) { this.cartListener = l; }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel();
        bar.setBackground(TEAL);
        bar.setPreferredSize(new Dimension(0, 8));
        return bar;
    }

    // ── Tabbed menu ──
    private JTabbedPane buildMenuTabs() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(TAB_FONT);
        tabbedPane.setBackground(PANEL_BG);
        tabbedPane.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);

        tabbedPane.addTab("Burger", buildItemsPanel(new ItemDef[]{
            new ItemDef("Burger", 8.99, "Beef, mayo, ketchup, lettuce, tomato, cheddar",
                        "images/burger.jpeg", false),
            new ItemDef("Chicken Sandwich", 8.99, "Chicken, mayo, pickles, tomato, lettuce, house sauce",
                        "images/chickenSandwich.jpeg", false),
        }));
        tabbedPane.addTab("Taco", buildItemsPanel(new ItemDef[]{
            new ItemDef("Chicken Taco", 6.49, "Chicken, cheese blend, tomato, guacamole (3 pcs)",
                        "images/chickenTaco.jpeg", false),
            new ItemDef("Beef Tacos", 7.29, "Beef, cheese blend, lettuce, sour cream (3 pcs)",
                        "images/beefTaco.jpeg", false),
        }));
        tabbedPane.addTab("Drink", buildItemsPanel(new ItemDef[]{
            new ItemDef("Shirley Temple", 4.49, "Ginger ale, cherry syrup, maraschino cherry",
                        "images/shirleyTemple.jpeg", true),
            new ItemDef("Watermelon Lemonade", 3.99, "Fresh lemons, watermelon juice",
                        "images/waterLemonade.jpeg", true),
        }));

        tabbedPane.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSelected ? TEAL : PANEL_BG);
                g2.fillRoundRect(x + 2, y + 2, w - 4, h - 2, 8, 8);
                g2.dispose();
            }

            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h, boolean isSelected) {
                if (isSelected) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(TEAL.darker());
                    g2.drawRoundRect(x + 2, y + 2, w - 4, h - 2, 8, 8);
                    g2.dispose();
                }
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {}

            @Override
            protected int calculateTabHeight(int tabPlacement, int tabIndex, int fontHeight) {
                return 48;
            }

            @Override
            protected int calculateTabWidth(int tabPlacement, int tabIndex, FontMetrics metrics) {
                return super.calculateTabWidth(tabPlacement, tabIndex, metrics) + 50;
            }
        });

        tabbedPane.addChangeListener((ChangeEvent e) -> updateTabColors());
        SwingUtilities.invokeLater(this::updateTabColors);
        return tabbedPane;
    }

    private void updateTabColors() {
        int sel = tabbedPane.getSelectedIndex();
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            tabbedPane.setForegroundAt(i, i == sel ? Color.WHITE : Color.DARK_GRAY);
        }
    }

    // ── Items panel ──
    private JPanel buildItemsPanel(ItemDef[] items) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(PANEL_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (ItemDef def : items) {
            panel.add(buildItemCard(def));
            panel.add(Box.createVerticalStrut(10));
        }

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(PANEL_BG);
        wrapper.add(panel, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel outer = new JPanel(new BorderLayout());
        outer.add(scroll, BorderLayout.CENTER);

        JButton cartBtn = new RoundedButton("Cart", 14);
        cartBtn.setFont(new Font("Franklin Gothic Medium", Font.BOLD, 20));
        cartBtn.setBackground(TEAL);
        cartBtn.setForeground(Color.WHITE);
        cartBtn.setPreferredSize(new Dimension(120, 44));
        cartBtn.addActionListener(e -> {
            if (cartListener != null) cartListener.actionPerformed(e);
        });
        JPanel cartBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 8));
        cartBtnPanel.setBackground(PANEL_BG);
        cartBtnPanel.add(cartBtn);
        outer.add(cartBtnPanel, BorderLayout.SOUTH);

        return outer;
    }

    // ── Single item card ──
    private JPanel buildItemCard(ItemDef def) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 230), 1, true),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        // Left: image
        JLabel imgLabel = new JLabel("", SwingConstants.CENTER);
        imgLabel.setPreferredSize(new Dimension(120, 110));
        imgLabel.setOpaque(true);
        imgLabel.setBackground(new Color(235, 240, 245));
        imgLabel.setBorder(BorderFactory.createLineBorder(new Color(210, 215, 220), 1, true));
        File imgFile = new File(def.imagePath);
        if (imgFile.exists()) {
            try {
                ImageIcon icon = new ImageIcon(imgFile.getAbsolutePath());
                if (icon.getIconWidth() > 1) {
                    Image img = icon.getImage().getScaledInstance(120, 110, Image.SCALE_SMOOTH);
                    imgLabel.setIcon(new ImageIcon(img));
                    imgLabel.setText("");
                } else {
                    imgLabel.setText(def.name);
                }
            } catch (Exception ex) {
                imgLabel.setText(def.name);
            }
        } else {
            imgLabel.setText(def.name);
        }
        card.add(imgLabel, BorderLayout.WEST);

        // Center: name + description + price
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(CARD_BG);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JLabel nameLabel = new JLabel(def.name);
        nameLabel.setFont(TITLE_FONT);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(nameLabel);

        JLabel descLabel = new JLabel(def.desc);
        descLabel.setFont(DESC_FONT);
        descLabel.setForeground(Color.GRAY);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(descLabel);

        infoPanel.add(Box.createVerticalStrut(4));

        JLabel priceLabel = new JLabel(String.format("$%.2f", def.price));
        priceLabel.setFont(PRICE_FONT);
        priceLabel.setForeground(PRICE_GREEN);
        priceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(priceLabel);

        card.add(infoPanel, BorderLayout.CENTER);

        // Right: stepper [ - ] qty [ + ]
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(CARD_BG);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        rightPanel.add(buildStepper(def));
        card.add(rightPanel, BorderLayout.EAST);

        return card;
    }

    // ── Stepper: [ - ] 0 [ + ] ──
    private JPanel buildStepper(ItemDef def) {
        JPanel stepper = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        stepper.setBackground(CARD_BG);

        JButton minusBtn = new RoundedButton("\u2212", 10);
        minusBtn.setFont(STEPPER_BTN_FONT);
        minusBtn.setBackground(new Color(220, 60, 60));
        minusBtn.setForeground(Color.WHITE);
        minusBtn.setPreferredSize(new Dimension(38, 38));
        minusBtn.setVisible(false);

        JLabel qtyLabel = new JLabel("0");
        qtyLabel.setFont(STEPPER_NUM_FONT);
        qtyLabel.setPreferredSize(new Dimension(36, 38));
        qtyLabel.setHorizontalAlignment(SwingConstants.CENTER);
        qtyLabel.setForeground(Color.DARK_GRAY);

        JButton plusBtn = new RoundedButton("+", 10);
        plusBtn.setFont(STEPPER_BTN_FONT);
        plusBtn.setBackground(TEAL);
        plusBtn.setForeground(Color.WHITE);
        plusBtn.setPreferredSize(new Dimension(38, 38));

        String cmd = def.name + "|" + def.price + "|" + def.isDrink;
        plusBtn.setActionCommand(cmd);

        plusBtn.addActionListener(e -> {
            int qty = cartQuantities.getOrDefault(def.name, 0) + 1;
            cartQuantities.put(def.name, qty);
            qtyLabel.setText(String.valueOf(qty));
            minusBtn.setVisible(qty > 0);
            if (addListener != null) addListener.actionPerformed(e);
        });

        minusBtn.addActionListener(e -> {
            int qty = cartQuantities.getOrDefault(def.name, 0) - 1;
            if (qty < 0) qty = 0;
            if (qty == 0) {
                cartQuantities.remove(def.name);
            } else {
                cartQuantities.put(def.name, qty);
            }
            qtyLabel.setText(qty == 0 ? "0" : String.valueOf(qty));
            minusBtn.setVisible(qty > 0);
            if (cartListener != null) {
                cartListener.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "SYNC"));
            }
        });

        stepper.add(minusBtn);
        stepper.add(qtyLabel);
        stepper.add(plusBtn);

        stepperPanels.put(def.name, stepper);
        stepperLabels.put(def.name, qtyLabel);

        return stepper;
    }

    // ── Bottom cart summary bar ──
    private JPanel buildCartSummaryBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(TEAL);
        bar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        cartSummaryLabel = new JLabel("Cart: 0 items  |  Total: $0.00");
        cartSummaryLabel.setFont(SUMMARY_FONT);
        cartSummaryLabel.setForeground(Color.WHITE);
        bar.add(cartSummaryLabel, BorderLayout.CENTER);

        return bar;
    }

    // ── Public API ──
    public void updateCartSummary(int totalItems, double totalPrice) {
        cartSummaryLabel.setText("Cart: " + totalItems + " items  |  Total: $" + String.format("%.2f", totalPrice));
    }

    public void setItemQty(String itemKey, int qty) {
        if (qty <= 0) {
            cartQuantities.remove(itemKey);
            qty = 0;
        } else {
            cartQuantities.put(itemKey, qty);
        }
        JLabel lbl = stepperLabels.get(itemKey);
        if (lbl != null) lbl.setText(qty == 0 ? "0" : String.valueOf(qty));
        JPanel sp = stepperPanels.get(itemKey);
        if (sp != null && sp.getComponent(0) instanceof JButton) {
            sp.getComponent(0).setVisible(qty > 0);
        }
    }

    public int getQty(String itemKey) {
        return cartQuantities.getOrDefault(itemKey, 0);
    }

    // ── Data class ──
    private static class ItemDef {
        String name; double price; String desc; String imagePath; boolean isDrink;
        ItemDef(String name, double price, String desc, String imagePath, boolean isDrink) {
            this.name = name; this.price = price; this.desc = desc;
            this.imagePath = imagePath; this.isDrink = isDrink;
        }
    }
}
