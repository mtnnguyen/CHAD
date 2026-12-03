package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.beans.PropertyChangeListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import entity.GameSummary;
import interface_adapter.OpeningRow;
import interface_adapter.OpeningsController;
import interface_adapter.OpeningsViewModel;

/** Shows how the user does in each opening: games, wins/draws/losses, win rate and honest notes. */
public class OpeningsPanel extends JPanel {

    private static final String[] COLUMNS = {"Opening", "Games", "W", "D", "L", "Win %", "Note"};

    private final OpeningsController controller;
    private final OpeningsViewModel viewModel;
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JLabel messageLabel = new JLabel(" ");
    private final PropertyChangeListener listener = event -> refresh();

    public OpeningsPanel(OpeningsController controller, OpeningsViewModel viewModel) {
        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JTable table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(0).setPreferredWidth(220);
        table.getColumnModel().getColumn(6).setPreferredWidth(220);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(messageLabel, BorderLayout.SOUTH);

        viewModel.addPropertyChangeListener(listener);
    }

    public void detach() {
        viewModel.removePropertyChangeListener(listener);
    }

    /** Runs the use case for these games and this player; the table updates through the view model. */
    public void analyze(List<GameSummary> games, String username) {
        controller.execute(games, username);
    }

    private void refresh() {
        tableModel.setRowCount(0);
        for (OpeningRow row : viewModel.getRows()) {
            tableModel.addRow(new Object[] {
                    row.opening(), row.games(), row.wins(), row.draws(), row.losses(), row.winRate(), row.note()});
        }
        messageLabel.setText(viewModel.getMessage());
    }

    /**
     * Asks for a username, then opens the openings table in a dialog. Called from the "Openings"
     * button in HomePage.
     */
    public static void open(Component parent, List<GameSummary> games,
                            OpeningsController controller, OpeningsViewModel viewModel) {
        if (games.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Import games first to see your openings.",
                    "Openings", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String username = JOptionPane.showInputDialog(parent, "Enter the username to analyze:",
                "Openings", JOptionPane.QUESTION_MESSAGE);
        if (username == null || username.isBlank()) {
            return;
        }

        OpeningsPanel panel = new OpeningsPanel(controller, viewModel);
        panel.analyze(games, username.strip());

        JDialog dialog = new JDialog(javax.swing.SwingUtilities.getWindowAncestor(parent),
                "CHAD - Openings", JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setContentPane(panel);
        dialog.setSize(900, 500);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        panel.detach();
    }
}
