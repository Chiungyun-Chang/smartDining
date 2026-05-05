package smartDining;

/**
 * @author Chiungyun
 */

import javax.swing.*;
import java.awt.*;

public class RoundedPanel extends JPanel {
    private int radius;
    private Color borderColor;
    private int borderWidth;

    public RoundedPanel(LayoutManager layout, int radius, Color borderColor, int borderWidth) {
        super(layout);
        this.radius = radius;
        this.borderColor = borderColor;
        this.borderWidth = borderWidth;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fill background
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

        // Draw border
        if (borderColor != null && borderWidth > 0) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(borderWidth));
            int offset = borderWidth / 2;
            g2.drawRoundRect(offset, offset, getWidth() - borderWidth, getHeight() - borderWidth, radius, radius);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
