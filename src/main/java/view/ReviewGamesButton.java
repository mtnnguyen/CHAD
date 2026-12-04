
package view;

import entity.GameSummary;
import interface_adapter.LibraryController;
import use_case.ReviewFilter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Toolbar button that prompts for a username and displays games to review
 * sorted in descending order of Elo lost.
 */
public class ReviewGamesButton extends JButton {

    private static final int REVIEWED_COLUMN = 1;
    private static final int REVIEW_COLUMN = 8;

    private final Frame owner;
    private final List<GameSummary> games;
    private final LibraryController library;

    public ReviewGamesButton(
            Frame owner,
            List<GameSummary> games,
            LibraryController library) {
        super("Review Games");
        this.owner = owner;
        this.games = games;
        this.library = library;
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

        String username = JOptionPane.showInputDialog(
                owner,
                "Enter username to review:",
                "Review Games",
                JOptionPane.QUESTION_MESSAGE
        );

        if (username == null || username.isBlank()) {
            return;
        }

        String trimmed = username.strip();
        List<GameSummary> reviewGames =
                ReviewFilter.gamesToReview(games, trimmed);

        if (reviewGames.isEmpty()) {
            JOptionPane.showMessageDialog(
                    owner,
                    "No games with Elo lost found for \"" + trimmed + "\".",
                    "Review Games",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        List<GameSummary> displayedGames = new ArrayList<>();

        // Review filter.
        JToggleButton unreviewedOnlyButton =
                new JToggleButton("Unreviewed only");

        unreviewedOnlyButton.setFont(UITheme.BUTTON);
        unreviewedOnlyButton.setBackground(UITheme.CARD_BACKGROUND);
        unreviewedOnlyButton.setForeground(UITheme.TEXT_PRIMARY);
        unreviewedOnlyButton.setFocusPainted(false);
        unreviewedOnlyButton.setOpaque(true);
        unreviewedOnlyButton.setBorder(
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        );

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
                return column == REVIEWED_COLUMN
                        || column == REVIEW_COLUMN;
            }

            @Override
            public void setValueAt(Object aValue, int row, int column) {
                if (column == REVIEWED_COLUMN
                        && aValue instanceof Boolean reviewed) {

                    GameSummary game = displayedGames.get(row);

                    try {
                        library.setReviewed(game, reviewed);
                        super.setValueAt(reviewed, row, column);

                        if (unreviewedOnlyButton.isSelected() && reviewed) {
                            SwingUtilities.invokeLater(() -> populateRows(
                                    this,
                                    reviewGames,
                                    displayedGames,
                                    trimmed,
                                    true
                            ));
                        }
                    }
                    catch (IOException ex) {
                        showSaveError(ex);
                    }
                }
                else if (column == REVIEW_COLUMN) {
                    GameSummary game = displayedGames.get(row);

                    String text = aValue == null
                            ? ""
                            : aValue.toString().strip();

                    try {
                        library.setReview(game, text);
                        super.setValueAt(text, row, column);
                    }
                    catch (IOException ex) {
                        showSaveError(ex);
                    }
                }
            }
        };

        populateRows(
                reviewModel,
                reviewGames,
                displayedGames,
                trimmed,
                false
        );

        unreviewedOnlyButton.addActionListener(e -> populateRows(
                reviewModel,
                reviewGames,
                displayedGames,
                trimmed,
                unreviewedOnlyButton.isSelected()
        ));

        // Filter toolbar.
        JPanel topBar = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 8)
        );
        topBar.setOpaque(false);
        topBar.add(unreviewedOnlyButton);

        // Apply the shared dark table theme.
        JTable reviewTable = new JTable(reviewModel);
        UITheme.styleTable(reviewTable);

        reviewTable.setFillsViewportHeight(true);
        reviewTable.putClientProperty(
                "terminateEditOnFocusLost",
                Boolean.TRUE
        );

        reviewTable.getColumnModel()
                .getColumn(0).setMaxWidth(50);

        reviewTable.getColumnModel()
                .getColumn(REVIEWED_COLUMN).setMaxWidth(80);

        reviewTable.getColumnModel()
                .getColumn(2).setMaxWidth(80);

        reviewTable.getColumnModel()
                .getColumn(REVIEW_COLUMN).setPreferredWidth(240);

        // Dark-themed review notes editor.
        JTextField reviewField = new JTextField();
        reviewField.setBackground(UITheme.CARD_BACKGROUND);
        reviewField.setForeground(UITheme.TEXT_PRIMARY);
        reviewField.setCaretColor(UITheme.TEXT_PRIMARY);
        reviewField.setFont(UITheme.BODY);

        DefaultCellEditor reviewEditor =
                new DefaultCellEditor(reviewField);

        reviewEditor.setClickCountToStart(1);

        reviewTable.getColumnModel()
                .getColumn(REVIEW_COLUMN)
                .setCellEditor(reviewEditor);

        // Main Review Planner dialog.
        JDialog dialog = new JDialog(
                owner,
                "Games to Review - " + trimmed,
                true
        );

        dialog.setSize(1100, 550);
        dialog.setLocationRelativeTo(owner);

        JPanel mainPanel = new JPanel(
                new BorderLayout(0, 20)
        );

        mainPanel.setBackground(UITheme.BACKGROUND);
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(28, 30, 28, 30)
        );

        // Header matching the Performance Dashboard.
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(
                new BoxLayout(header, BoxLayout.Y_AXIS)
        );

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

        // Header and filter section.
        JPanel topSection = new JPanel();
        topSection.setOpaque(false);
        topSection.setLayout(
                new BoxLayout(topSection, BoxLayout.Y_AXIS)
        );

        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        topBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        topSection.add(header);
        topSection.add(Box.createVerticalStrut(18));
        topSection.add(topBar);

        mainPanel.add(topSection, BorderLayout.NORTH);

        // Dark table container.
        JScrollPane scrollPane = new JScrollPane(reviewTable);
        scrollPane.setBorder(
                BorderFactory.createEmptyBorder()
        );
        scrollPane.getViewport()
                .setBackground(UITheme.TABLE_BACKGROUND);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        dialog.setContentPane(mainPanel);
        dialog.setVisible(true);
    }

    /**
     * Populates the review table using the selected filter.
     */
    private void populateRows(
            DefaultTableModel model,
            List<GameSummary> allReviewGames,
            List<GameSummary> displayedGames,
            String username,
            boolean unreviewedOnly) {

        model.setRowCount(0);
        displayedGames.clear();

        for (GameSummary game : allReviewGames) {
            boolean reviewed = library.isReviewed(game);

            if (unreviewedOnly && reviewed) {
                continue;
            }

            displayedGames.add(game);

            int eloLost = Math.abs(
                    ReviewFilter.ratingDiffFor(game, username)
            );

            model.addRow(new Object[]{
                    displayedGames.size(),
                    reviewed,
                    eloLost,
                    game.white(),
                    game.black(),
                    game.result(),
                    game.date(),
                    game.event(),
                    library.reviewFor(game)
            });
        }
    }

    /**
     * Displays an error when review data cannot be saved.
     */
    private void showSaveError(IOException ex) {
        JOptionPane.showMessageDialog(
                owner,
                "Could not save your library:\n" + ex.getMessage(),
                "Save failed",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
