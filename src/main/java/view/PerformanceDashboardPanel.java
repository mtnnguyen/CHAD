package view;

import entity.GameSummary;
import entity.PerformanceFilter;
import entity.PerformanceStats;
import entity.TimeControlFilter;
import interface_adapter.PerformanceController;
import interface_adapter.PerformanceViewModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.Locale;

public class PerformanceDashboardPanel extends JPanel {

    private static final Color BACKGROUND = new Color(17, 24, 32);
    private static final Color TEXT_PRIMARY = new Color(244, 247, 250);
    private static final Color TEXT_MUTED = new Color(155, 170, 183);
    private static final Color CARD_BACKGROUND = new Color(32, 44, 55);
    private static final Color GREEN = new Color(128, 219, 173);
    private static final Color RED = new Color(240, 148, 148);
    private static final Color NEUTRAL = new Color(184, 196, 206);

    private static final int CARD_RADIUS = 18;

    private final PerformanceController controller;
    private final PerformanceViewModel viewModel;

    private final JLabel totalGamesValue = new JLabel("0");
    private final JLabel winsValue = new JLabel("0");
    private final JLabel drawsValue = new JLabel("0");
    private final JLabel lossesValue = new JLabel("0");
    private final JLabel winRateValue = new JLabel("0.0%");

    private final ResultsBreakdownPanel resultsBar =
            new ResultsBreakdownPanel();

    private final JLabel resultsSummary = new JLabel();
    private final JLabel winsLegend = new JLabel();
    private final JLabel drawsLegend = new JLabel();
    private final JLabel lossesLegend = new JLabel();

    private final JComboBox<PerformanceFilter> colourFilter =
            new JComboBox<>(PerformanceFilter.values());

    private final JComboBox<TimeControlFilter> timeFilter =
            new JComboBox<>(TimeControlFilter.values());

    private List<GameSummary> games = List.of();
    private String username = "";

    public PerformanceDashboardPanel(
            PerformanceController controller,
            PerformanceViewModel viewModel
    ) {
        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new BorderLayout(0, 24));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));

        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        JPanel header = buildHeader();
        header.setAlignmentX(LEFT_ALIGNMENT);

        JPanel filters = buildFilters();
        filters.setAlignmentX(LEFT_ALIGNMENT);

        topSection.add(header);
        topSection.add(Box.createVerticalStrut(24));
        topSection.add(filters);

        add(topSection, BorderLayout.NORTH);

        JPanel dashboardContent = new JPanel();
        dashboardContent.setOpaque(false);
        dashboardContent.setLayout(
                new BoxLayout(dashboardContent, BoxLayout.Y_AXIS)
        );

        JPanel statisticsCards = buildStatisticsCards();
        statisticsCards.setAlignmentX(LEFT_ALIGNMENT);
        statisticsCards.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 115)
        );

        JPanel resultsCard = buildResultsCard();
        resultsCard.setAlignmentX(LEFT_ALIGNMENT);
        resultsCard.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 155)
        );

        dashboardContent.add(statisticsCards);
        dashboardContent.add(Box.createVerticalStrut(20));
        dashboardContent.add(resultsCard);
        dashboardContent.add(Box.createVerticalGlue());

        add(dashboardContent, BorderLayout.CENTER);

        updateStatistics(viewModel.getStats());

        viewModel.addPropertyChangeListener(event -> {
            if ("stats".equals(event.getPropertyName())) {
                PerformanceStats stats =
                        (PerformanceStats) event.getNewValue();

                if (SwingUtilities.isEventDispatchThread()) {
                    updateStatistics(stats);
                }
                else {
                    SwingUtilities.invokeLater(
                            () -> updateStatistics(stats)
                    );
                }
            }
        });
    }

    /**
     * Supplies the imported games and player to analyze.
     *
     * @param games the imported games
     * @param username the player whose results are displayed
     */
    public void setGames(List<GameSummary> games, String username) {
        this.games = List.copyOf(games);
        this.username = username.strip();
        refreshStatistics();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("CHAD  /  ANALYTICS");
        eyebrow.setFont(new Font("SansSerif", Font.BOLD, 11));
        eyebrow.setForeground(TEXT_MUTED);

        JLabel title = new JLabel("Performance Overview");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Your chess results at a glance");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        textPanel.add(eyebrow);
        textPanel.add(Box.createVerticalStrut(8));
        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(6));
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);
        return header;
    }

    private JPanel buildFilters() {
        JPanel filters = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 0)
        );
        filters.setOpaque(false);

        JLabel colourLabel = createFilterLabel("PLAYING AS");
        JLabel timeLabel = createFilterLabel("TIME CONTROL");

        styleComboBox(colourFilter);
        styleComboBox(timeFilter);

        colourFilter.addActionListener(event -> refreshStatistics());
        timeFilter.addActionListener(event -> refreshStatistics());

        filters.add(colourLabel);
        filters.add(colourFilter);
        filters.add(Box.createHorizontalStrut(18));
        filters.add(timeLabel);
        filters.add(timeFilter);

        return filters;
    }

    private JLabel createFilterLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(TEXT_MUTED);
        return label;
    }

    private void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(new Font("SansSerif", Font.BOLD, 12));
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(new Color(35, 45, 55));
        comboBox.setFocusable(false);
        comboBox.setPreferredSize(new Dimension(125, 34));

        comboBox.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel(
                    value == null ? "" : value.toString()
            );

            label.setOpaque(true);
            label.setFont(new Font("SansSerif", Font.BOLD, 12));
            label.setBorder(
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
            );

            if (isSelected && index >= 0) {
                label.setBackground(new Color(65, 125, 100));
                label.setForeground(Color.WHITE);
            }
            else {
                label.setBackground(Color.WHITE);
                label.setForeground(new Color(35, 45, 55));
            }

            return label;
        });
    }

    private JPanel buildStatisticsCards() {
        JPanel cards = new JPanel(new GridLayout(1, 5, 12, 0));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(900, 115));

        cards.add(createStatCard(
                "TOTAL GAMES", totalGamesValue, TEXT_PRIMARY
        ));
        cards.add(createStatCard(
                "WINS", winsValue, GREEN
        ));
        cards.add(createStatCard(
                "DRAWS", drawsValue, NEUTRAL
        ));
        cards.add(createStatCard(
                "LOSSES", lossesValue, RED
        ));
        cards.add(createStatCard(
                "WIN RATE", winRateValue, GREEN
        ));

        return cards;
    }

    private JPanel createStatCard(
            String label,
            JLabel value,
            Color valueColor
    ) {
        JPanel card = new RoundedPanel(
                CARD_BACKGROUND,
                CARD_RADIUS
        );

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(
                BorderFactory.createEmptyBorder(20, 18, 20, 18)
        );

        JLabel caption = new JLabel(label);
        caption.setFont(new Font("SansSerif", Font.BOLD, 11));
        caption.setForeground(TEXT_MUTED);

        value.setFont(new Font("SansSerif", Font.BOLD, 26));
        value.setForeground(valueColor);

        card.add(caption);
        card.add(Box.createVerticalStrut(12));
        card.add(value);

        return card;
    }

    private JPanel buildResultsCard() {
        JPanel card = new RoundedPanel(
                CARD_BACKGROUND,
                CARD_RADIUS
        );

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.setAlignmentX(LEFT_ALIGNMENT);

        JLabel title = new JLabel("Results Breakdown");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(TEXT_PRIMARY);

        resultsSummary.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );
        resultsSummary.setForeground(TEXT_MUTED);

        heading.add(title, BorderLayout.WEST);
        heading.add(resultsSummary, BorderLayout.EAST);

        resultsBar.setAlignmentX(LEFT_ALIGNMENT);
        resultsBar.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 20)
        );

        JPanel legend = new JPanel(
                new GridLayout(1, 3, 12, 0)
        );
        legend.setOpaque(false);
        legend.setAlignmentX(LEFT_ALIGNMENT);

        styleLegend(winsLegend, GREEN);
        styleLegend(drawsLegend, NEUTRAL);
        styleLegend(lossesLegend, RED);

        legend.add(winsLegend);
        legend.add(drawsLegend);
        legend.add(lossesLegend);

        card.add(heading);
        card.add(Box.createVerticalStrut(14));
        card.add(resultsBar);
        card.add(Box.createVerticalStrut(12));
        card.add(legend);

        return card;
    }

    private void styleLegend(JLabel label, Color color) {
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(color);
    }

    private void refreshStatistics() {
        if (username.isBlank()) {
            return;
        }

        PerformanceFilter selectedColour =
                (PerformanceFilter) colourFilter.getSelectedItem();

        TimeControlFilter selectedTime =
                (TimeControlFilter) timeFilter.getSelectedItem();

        controller.execute(
                games,
                username,
                selectedColour,
                selectedTime
        );
    }

    private void updateStatistics(PerformanceStats stats) {
        totalGamesValue.setText(
                Integer.toString(stats.totalGames())
        );
        winsValue.setText(Integer.toString(stats.wins()));
        drawsValue.setText(Integer.toString(stats.draws()));
        lossesValue.setText(Integer.toString(stats.losses()));

        winRateValue.setText(
                String.format(Locale.US, "%.1f%%", stats.winRate())
        );

        resultsBar.setStats(stats);

        int total = stats.totalGames();

        resultsSummary.setText(
                total == 0
                        ? "No completed games"
                        : total + " completed games"
        );

        winsLegend.setText(
                formatLegend("Wins", stats.wins(), total)
        );
        drawsLegend.setText(
                formatLegend("Draws", stats.draws(), total)
        );
        lossesLegend.setText(
                formatLegend("Losses", stats.losses(), total)
        );
    }

    private String formatLegend(String label, int count, int total) {
        double percentage = total == 0
                ? 0.0
                : 100.0 * count / total;

        return String.format(
                Locale.US,
                "%s  %d (%.1f%%)",
                label,
                count,
                percentage
        );
    }
}
