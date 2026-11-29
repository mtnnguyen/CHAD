package view;

import entity.GameSummary;
import use_case.ReviewFilter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Toolbar button that prompts for a username and displays games to review
 * sorted in descending order of Elo lost.
 */
public class ReviewGamesButton extends JButton {

    private final Frame owner;
    private final List<GameSummary> games;

    public ReviewGamesButton(Frame owner, List<GameSummary> games) {
        super("Review Games");
        this.owner = owner;
        this.games = games;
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

        String[] columns = {"#", "Elo Lost", "White", "Black", "Result", "Date", "Event"};
        DefaultTableModel reviewModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (int i = 0; i < reviewGames.size(); i++) {
            GameSummary game = reviewGames.get(i);
            int eloLost = Math.abs(ReviewFilter.ratingDiffFor(game, trimmed));
            reviewModel.addRow(new Object[]{
                    i + 1,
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
        reviewTable.getColumnModel().getColumn(1).setMaxWidth(80);

        JDialog dialog = new JDialog(owner, "Games to Review - " + trimmed, true);
        dialog.setSize(800, 450);
        dialog.setLocationRelativeTo(owner);
        dialog.setLayout(new BorderLayout());
        dialog.add(new JScrollPane(reviewTable), BorderLayout.CENTER);
        dialog.setVisible(true);
    }
}
