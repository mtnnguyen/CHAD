package view;

import entity.PerformanceStats;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

public class ResultsBreakdownPanel extends JComponent {

    private static final Color BACKGROUND = new Color(48, 60, 72);
    private static final Color WIN_COLOR = new Color(128, 219, 173);
    private static final Color DRAW_COLOR = new Color(184, 196, 206);
    private static final Color LOSS_COLOR = new Color(240, 148, 148);

    private PerformanceStats stats = new PerformanceStats(0, 0, 0, 0);

    public ResultsBreakdownPanel() {
        setPreferredSize(new Dimension(500, 20));
    }

    public void setStats(PerformanceStats newStats) {
        this.stats = newStats;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();

        try {
            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            // Clip all coloured segments to one rounded outline.
            RoundRectangle2D roundedBar = new RoundRectangle2D.Double(
                    0, 0, width, height, height, height
            );
            g.setClip(roundedBar);

            g.setColor(BACKGROUND);
            g.fill(roundedBar);

            int total = stats.totalGames();
            if (total <= 0) {
                return;
            }

            int winsWidth = (int) Math.round(
                    (double) stats.wins() * width / total
            );

            int drawsWidth = (int) Math.round(
                    (double) stats.draws() * width / total
            );

            int lossesWidth = width - winsWidth - drawsWidth;

            g.setColor(WIN_COLOR);
            g.fillRect(0, 0, winsWidth, height);

            g.setColor(DRAW_COLOR);
            g.fillRect(winsWidth, 0, drawsWidth, height);

            g.setColor(LOSS_COLOR);
            g.fillRect(
                    winsWidth + drawsWidth,
                    0,
                    lossesWidth,
                    height
            );
        }
        finally {
            g.dispose();
        }
    }
}
