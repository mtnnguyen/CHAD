package view;

import data_access.LibraryStore;
import entity.GameSummary;
import use_case.ReviewFilter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.List;

/**
 * Toolbar button that prompts for a username and displays games to review
 * sorted in descending order of Elo lost.
 */
public class ReviewGamesButton extends JButton {

    private static final int REVIEWED_COLUMN = 1;

    private final Frame owner;
    private final List<GameSummary> games;
    private final LibraryStore library;

    public ReviewGamesButton(Frame owner, List<GameSummary> games, LibraryStore library) {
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

        String[] columns = {"#", "Reviewed", "Elo Lost", "White", "Black", "Result", "Date", "Event"};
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
                return column == REVIEWED_COLUMN;
            }

            @Override
            public void setValueAt(Object aValue, int row, int column) {
                if (column == REVIEWED_COLUMN && aValue instanceof Boolean reviewed) {
                    GameSummary game = reviewGames.get(row);
                    try {
                        library.setReviewed(game, reviewed);
                        super.setValueAt(reviewed, row, column);
                    }
                    catch (IOException ex) {
                        JOptionPane.showMessageDialog(owner,
                                "Could not save your library:\n" + ex.getMessage(),
                                "Save failed", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        };

        for (int i = 0; i < reviewGames.size(); i++) {
            GameSummary game = reviewGames.get(i);
            int eloLost = Math.abs(ReviewFilter.ratingDiffFor(game, trimmed));
            reviewModel.addRow(new Object[]{
                    i + 1,
                    library.isReviewed(game),
                    eloLost,
                    game.white(),
                    game.black(),
                    game.result(),
                    game.date(),
                    game.event()
            });
        }

        JTable reviewTable = new JTable(reviewModel);
        reviewTable.setRowHeight(26);
        reviewTable.setFillsViewportHeight(true);
        reviewTable.getColumnModel().getColumn(0).setMaxWidth(50);
        reviewTable.getColumnModel().getColumn(REVIEWED_COLUMN).setMaxWidth(80);
        reviewTable.getColumnModel().getColumn(2).setMaxWidth(80);

        JDialog dialog = new JDialog(owner, "Games to Review - " + trimmed, true);
        dialog.setSize(850, 450);
        dialog.setLocationRelativeTo(owner);
        dialog.setLayout(new BorderLayout());
        dialog.add(new JScrollPane(reviewTable), BorderLayout.CENTER);
        dialog.setVisible(true);
    }
}
