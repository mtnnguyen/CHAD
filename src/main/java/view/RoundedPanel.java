package view;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * A reusable Swing panel with rounded corners.
 */
public class RoundedPanel extends JPanel {

    private final int cornerRadius;

    public RoundedPanel(Color backgroundColor, int cornerRadius) {
        this.cornerRadius = cornerRadius;
        setBackground(backgroundColor);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();

        try {
            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g.setColor(getBackground());
            g.fill(new RoundRectangle2D.Double(
                    0,
                    0,
                    getWidth(),
                    getHeight(),
                    cornerRadius,
                    cornerRadius
            ));
        }
        finally {
            g.dispose();
        }

        super.paintComponent(graphics);
    }
}
