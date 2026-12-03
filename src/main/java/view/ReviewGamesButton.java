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

    public ReviewGamesButton(Frame owner, List<GameSummary> games, LibraryController library) {
        super("Review Games");
        this.owner = owner;
        this.games = games;
        this.library = library;
        addActionListener(e -> showReviewGames());
    }

    private void showReviewGames() {
        if (games.isEmpty()) {
            JOptionPane.showMessageDialog(owner, "Import games first before reviewing.",
                    "Review Games", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String username = JOptionPane.showInputDialog(
                owner,
                "Enter username to review:",
                "Review Games",
                JOptionPane.QUESTION_MESSAGE);

        if (username == null || username.isBlank()) {
            return;
        }

        String trimmed = username.strip();
        List<GameSummary> reviewGames = ReviewFilter.gamesToReview(games, trimmed);

        if (reviewGames.isEmpty()) {
            JOptionPane.showMessageDialog(owner,
                    "No games with Elo lost found for \"" + trimmed + "\".",
                    "Review Games",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        List<GameSummary> displayedGames = new ArrayList<>();
        JToggleButton unreviewedOnlyButton = new JToggleButton("Unreviewed only");

        String[] columns = {"#", "Reviewed", "Elo Lost", "White", "Black", "Result", "Date", "Event", "Review"};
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
                if (column == REVIEWED_COLUMN && aValue instanceof Boolean reviewed) {
                    GameSummary game = displayedGames.get(row);
                    try {
                        library.setReviewed(game, reviewed);
                        super.setValueAt(reviewed, row, column);
                        if (unreviewedOnlyButton.isSelected() && reviewed) {
                            SwingUtilities.invokeLater(() -> populateRows(
                                    this, reviewGames, displayedGames, trimmed, true));
                        }
                    }
                    catch (IOException ex) {
                        showSaveError(ex);
                    }
                }
                else if (column == REVIEW_COLUMN) {
                    GameSummary game = displayedGames.get(row);
                    String text = aValue == null ? "" : aValue.toString().strip();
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

        populateRows(reviewModel, reviewGames, displayedGames, trimmed, false);

        unreviewedOnlyButton.addActionListener(e -> populateRows(
                reviewModel, reviewGames, displayedGames, trimmed, unreviewedOnlyButton.isSelected()));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        topBar.add(unreviewedOnlyButton);

        JTable reviewTable = new JTable(reviewModel);
        reviewTable.setRowHeight(26);
        reviewTable.setFillsViewportHeight(true);
        reviewTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        reviewTable.getColumnModel().getColumn(0).setMaxWidth(50);
        reviewTable.getColumnModel().getColumn(REVIEWED_COLUMN).setMaxWidth(80);
        reviewTable.getColumnModel().getColumn(2).setMaxWidth(80);
        reviewTable.getColumnModel().getColumn(REVIEW_COLUMN).setPreferredWidth(240);

        DefaultCellEditor reviewEditor = new DefaultCellEditor(new JTextField());
        reviewEditor.setClickCountToStart(1);
        reviewTable.getColumnModel().getColumn(REVIEW_COLUMN).setCellEditor(reviewEditor);

        JDialog dialog = new JDialog(owner, "Games to Review - " + trimmed, true);
        dialog.setSize(1000, 450);
        dialog.setLocationRelativeTo(owner);
        dialog.setLayout(new BorderLayout());
        dialog.add(topBar, BorderLayout.NORTH);
        dialog.add(new JScrollPane(reviewTable), BorderLayout.CENTER);
        dialog.setVisible(true);
    }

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
            int eloLost = Math.abs(ReviewFilter.ratingDiffFor(game, username));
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

    private void showSaveError(IOException ex) {
        JOptionPane.showMessageDialog(owner,
                "Could not save your library:\n" + ex.getMessage(),
                "Save failed", JOptionPane.ERROR_MESSAGE);
    }
}
