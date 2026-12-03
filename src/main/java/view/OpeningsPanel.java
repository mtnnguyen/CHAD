package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.Box;
import javax.swing.BoxLayout;

import entity.GameSummary;
import interface_adapter.OpeningRow;
import interface_adapter.OpeningsController;
import interface_adapter.OpeningsPresenter;
import interface_adapter.OpeningsViewModel;
import use_case.OpeningResultMapper;
import use_case.OpeningsInteractor;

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

    public OpeningsPanel(OpeningsController controller, OpeningsViewModel viewModel) {
        this.controller = controller;
        this.viewModel = viewModel;

        setLayout(new BorderLayout(0, 20));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("CHAD  /  ANALYTICS");
        eyebrow.setFont(UITheme.LABEL);
        eyebrow.setForeground(UITheme.TEXT_MUTED);

        JLabel title = UITheme.createTitle("Opening Analysis");

        JLabel subtitle = UITheme.createMutedLabel(
                "Explore your chess openings and performance"
        );

        header.add(eyebrow);
        header.add(Box.createVerticalStrut(8));
        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);

        add(header, BorderLayout.NORTH);

        JTable table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(0).setPreferredWidth(220);
        table.getColumnModel().getColumn(6).setPreferredWidth(220);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(UITheme.TABLE_BACKGROUND);

        add(scrollPane, BorderLayout.CENTER);

        messageLabel.setFont(UITheme.BODY);
        messageLabel.setForeground(UITheme.TEXT_MUTED);
        add(messageLabel, BorderLayout.SOUTH);

        viewModel.addPropertyChangeListener(event -> refresh());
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
    public static void open(Component parent, List<GameSummary> games) {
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

        OpeningsViewModel viewModel = new OpeningsViewModel();
        OpeningsController controller = new OpeningsController(
                new OpeningsInteractor(new OpeningResultMapper(), new OpeningsPresenter(viewModel)));
        OpeningsPanel panel = new OpeningsPanel(controller, viewModel);
        panel.analyze(games, username.strip());

        JDialog dialog = new JDialog(javax.swing.SwingUtilities.getWindowAncestor(parent),
                "CHAD - Openings", JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setContentPane(panel);
        dialog.setSize(900, 500);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
