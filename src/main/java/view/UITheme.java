package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Font;

/**
 * Shared visual theme for the CHAD application.
 * Based on the existing Performance Dashboard design.
 */
public final class UITheme {

    // Colors
    public static final Color BACKGROUND = new Color(17, 24, 32);
    public static final Color CARD_BACKGROUND = new Color(32, 44, 55);
    public static final Color TEXT_PRIMARY = new Color(244, 247, 250);
    public static final Color TEXT_MUTED = new Color(155, 170, 183);

    public static final Color GREEN = new Color(128, 219, 173);
    public static final Color RED = new Color(240, 148, 148);
    public static final Color NEUTRAL = new Color(184, 196, 206);

    public static final Color ACCENT = new Color(65, 125, 100);
    public static final Color TABLE_BACKGROUND = new Color(32, 44, 55);
    public static final Color TABLE_SELECTION = new Color(47, 83, 76);

    // Dimensions
    public static final int CARD_RADIUS = 18;
    public static final int PAGE_PADDING = 28;

    // Typography
    public static final Font PAGE_TITLE =
            new Font("SansSerif", Font.BOLD, 28);

    public static final Font SECTION_TITLE =
            new Font("SansSerif", Font.BOLD, 16);

    public static final Font BODY =
            new Font("SansSerif", Font.PLAIN, 13);

    public static final Font LABEL =
            new Font("SansSerif", Font.BOLD, 11);

    public static final Font BUTTON =
            new Font("SansSerif", Font.BOLD, 12);

    private UITheme() {
        // Utility class.
    }

    /**
     * Creates a rounded card using the shared dashboard style.
     */
    public static JPanel createCard() {
        return new RoundedPanel(CARD_BACKGROUND, CARD_RADIUS);
    }

    /**
     * Creates a title label.
     */
    public static JLabel createTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(PAGE_TITLE);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    /**
     * Creates a section heading.
     */
    public static JLabel createSectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SECTION_TITLE);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    /**
     * Creates muted descriptive text.
     */
    public static JLabel createMutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY);
        label.setForeground(TEXT_MUTED);
        return label;
    }

    /**
     * Styles a standard action button.
     */
    public static void styleButton(JButton button) {
        button.setFont(BUTTON);
        button.setBackground(ACCENT);
        button.setForeground(TEXT_PRIMARY);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
    }

    /**
     * Styles a table using the CHAD dark theme.
     */
    public static void styleTable(JTable table) {
        table.setBackground(TABLE_BACKGROUND);
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(TABLE_SELECTION);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setGridColor(BACKGROUND);
        table.setRowHeight(28);
        table.setFont(BODY);
        table.setShowGrid(false);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(CARD_BACKGROUND);
        header.setForeground(TEXT_PRIMARY);
        header.setFont(LABEL);
    }
}
