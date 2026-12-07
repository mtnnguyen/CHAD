package view;

import entity.GameSummary;
import interface_adapter.ReviewGameRow;
import interface_adapter.ReviewGamesController;
import interface_adapter.ReviewGamesViewModel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.beans.PropertyChangeListener;
import java.util.List;

/**
 * Toolbar button that lets the user choose a player and displays games to review
 * sorted in descending order of Elo lost.
 */
public class ReviewGamesButton extends JButton {

    private static final int REVIEWED_COLUMN = 1;
    private static final int REVIEW_COLUMN = 8;

    private final Frame owner;
    private final List<GameSummary> games;
    private final ReviewGamesController reviewController;
    private final ReviewGamesViewModel viewModel;

    public ReviewGamesButton(
            Frame owner,
            List<GameSummary> games,
            ReviewGamesController reviewController,
            ReviewGamesViewModel viewModel) {
        super("Review Games");
        this.owner = owner;
        this.games = games;
        this.reviewController = reviewController;
        this.viewModel = viewModel;
        addActionListener(e -> showReviewGames());
    }

    private void showReviewGames() {
        if (games.isEmpty()) {
            JOptionPane.showMessageDialog(
                    owner,
                    "Import games first before reviewing.",
                    "Review Games",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        List<String> players = reviewController.availablePlayers(games);
        if (players.isEmpty()) {
            JOptionPane.showMessageDialog(
                    owner,
                    "No players found in the imported games.",
                    "Review Games",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        Object selected = JOptionPane.showInputDialog(
                owner,
                "Select a player to review:",
                "Review Games",
                JOptionPane.QUESTION_MESSAGE,
                null,
                players.toArray(String[]::new),
                players.get(0)
        );

        if (selected == null) {
            return;
        }

        String trimmed = selected.toString().strip();
        reviewController.load(games, trimmed, false);

        if (viewModel.getTotalGames() == 0) {
            JOptionPane.showMessageDialog(
                    owner,
                    viewModel.getMessage(),
                    "Review Games",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        // Review filter.
        JToggleButton unreviewedOnlyButton = new JToggleButton("Unreviewed only");
        unreviewedOnlyButton.setFont(UITheme.BUTTON);
        unreviewedOnlyButton.setBackground(UITheme.CARD_BACKGROUND);
        unreviewedOnlyButton.setForeground(UITheme.TEXT_PRIMARY);
        unreviewedOnlyButton.setFocusPainted(false);
        unreviewedOnlyButton.setOpaque(true);
        unreviewedOnlyButton.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        // Review table.
        String[] columns = {
                "#",
                "Reviewed",
                "Elo Lost",
                "White",
                "Black",
                "Result",
                "Date",
                "Event",
                "Review"
        };

        DefaultTableModel reviewModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0 || column == 2) {
                    return Integer.class;
                }
                if (column == REVIEWED_COLUMN) {
                    return Boolean.class;
                }
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == REVIEWED_COLUMN || column == REVIEW_COLUMN;
            }

            @Override
            public void setValueAt(Object aValue, int row, int column) {
                List<ReviewGameRow> currentRows = viewModel.getRows();
                if (row < 0 || row >= currentRows.size()) {
                    return;
                }
                GameSummary game = currentRows.get(row).game();
                boolean unreviewedOnly = unreviewedOnlyButton.isSelected();

                if (column == REVIEWED_COLUMN && aValue instanceof Boolean reviewed) {
                    SwingUtilities.invokeLater(() -> reviewController.setReviewed(
                            game, reviewed, games, trimmed, unreviewedOnly));
                }
                else if (column == REVIEW_COLUMN) {
                    String text = aValue == null ? "" : aValue.toString();
                    SwingUtilities.invokeLater(() -> reviewController.setReview(
                            game, text, games, trimmed, unreviewedOnly));
                }
            }
        };

        renderRows(reviewModel, viewModel.getRows());

        PropertyChangeListener listener = evt -> {
            if (ReviewGamesViewModel.PROPERTY.equals(evt.getPropertyName())) {
                renderRows(reviewModel, viewModel.getRows());
            }
            else if (ReviewGamesViewModel.ERROR_PROPERTY.equals(evt.getPropertyName())) {
                JOptionPane.showMessageDialog(
                        owner,
                        viewModel.getErrorMessage(),
                        "Save failed",
                        JOptionPane.ERROR_MESSAGE
                );
                renderRows(reviewModel, viewModel.getRows());
            }
        };
        viewModel.addPropertyChangeListener(listener);

        unreviewedOnlyButton.addActionListener(e ->
                reviewController.load(games, trimmed, unreviewedOnlyButton.isSelected()));

        // Filter toolbar.
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        topBar.setOpaque(false);
        topBar.add(unreviewedOnlyButton);

        // Apply the shared dark table theme.
        JTable reviewTable = new JTable(reviewModel);
        UITheme.styleTable(reviewTable);
        reviewTable.setFillsViewportHeight(true);
        reviewTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        reviewTable.getColumnModel().getColumn(0).setMaxWidth(50);
        reviewTable.getColumnModel().getColumn(REVIEWED_COLUMN).setMaxWidth(80);
        reviewTable.getColumnModel().getColumn(2).setMaxWidth(80);
        reviewTable.getColumnModel().getColumn(REVIEW_COLUMN).setPreferredWidth(240);

        // Dark-themed review notes editor.
        JTextField reviewField = new JTextField();
        reviewField.setBackground(UITheme.CARD_BACKGROUND);
        reviewField.setForeground(UITheme.TEXT_PRIMARY);
        reviewField.setCaretColor(UITheme.TEXT_PRIMARY);
        reviewField.setFont(UITheme.BODY);

        DefaultCellEditor reviewEditor = new DefaultCellEditor(reviewField);
        reviewEditor.setClickCountToStart(1);
        reviewTable.getColumnModel().getColumn(REVIEW_COLUMN).setCellEditor(reviewEditor);

        // Main Review Planner dialog.
        JDialog dialog = new JDialog(owner, "Games to Review - " + trimmed, true);
        dialog.setSize(1100, 550);
        dialog.setLocationRelativeTo(owner);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(UITheme.BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));

        // Header matching the Performance Dashboard.
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("CHAD  /  REVIEW");
        eyebrow.setFont(UITheme.LABEL);
        eyebrow.setForeground(UITheme.TEXT_MUTED);

        JLabel title = UITheme.createTitle("Review Planner");
        JLabel subtitle = UITheme.createMutedLabel(
                "Prioritize your games by Elo lost and track your progress"
        );

        header.add(eyebrow);
        header.add(Box.createVerticalStrut(8));
        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);

        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));

        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        topBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        topSection.add(header);
        topSection.add(Box.createVerticalStrut(18));
        topSection.add(topBar);

        mainPanel.add(topSection, BorderLayout.NORTH);

        // Dark table container.
        JScrollPane scrollPane = new JScrollPane(reviewTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(UITheme.TABLE_BACKGROUND);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        dialog.setContentPane(mainPanel);
        try {
            dialog.setVisible(true);
        }
        finally {
            viewModel.removePropertyChangeListener(listener);
        }
    }

    private static void renderRows(DefaultTableModel model, List<ReviewGameRow> rows) {
        model.setRowCount(0);
        for (ReviewGameRow row : rows) {
            model.addRow(new Object[]{
                    row.index(),
                    row.reviewed(),
                    row.eloLost(),
                    row.white(),
                    row.black(),
                    row.result(),
                    row.date(),
                    row.event(),
                    row.review()
            });
        }
    }
}
