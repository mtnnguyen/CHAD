package view;

import data_access.GameStore;
import entity.GameSummary;
import data_access.LibraryStore;
import data_access.ImportLiChess;
import data_access.PgnParser;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;

import interface_adapter.PerformanceController;
import interface_adapter.PerformancePresenter;
import interface_adapter.PerformanceViewModel;
import use_case.PerformanceCalculator;
import use_case.PerformanceInteractor;

public class HomePage extends JFrame {

    private static final String EMPTY_CARD = "empty";
    private static final String LIST_CARD = "list";

    private final List<GameSummary> games = new ArrayList<>();
    private final LibraryController controller;
    private final JButton importButton = new JButton("Import Games");
    private final GameTableModel tableModel = new GameTableModel();
    private final GameStore gameStore = new GameStore();
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JLabel emptyLabel = new JLabel("Import a PGN file to see your games here.", SwingConstants.CENTER);
    private final JLabel status = new JLabel(" No games imported");
    private final JTextField searchField = new JTextField(22);
    private final JCheckBox bookmarkedOnly = new JCheckBox("Bookmarked only");
    private JTable table;
    private String importMessage = "";

    public HomePage(LibraryController controller) {
        super("Chess Game Analyzer");
        this.controller = controller;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        add(status, BorderLayout.SOUTH);
        // Restore saved games before displaying the table.
        try {
            games.addAll(gameStore.load());
        } catch (IOException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not load saved games.\n" + ex.getMessage()
                            + "\nYou can still import games. Before saving, CHAD will try to preserve"
                            + "\nthe old library in a games-recovery-*.pgn file in the same folder."
                            + "\nIf that fails, imported games will remain available for this session only.",
                    "Load failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
        refreshTable();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("Chess Game Analyzer");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        importButton.addActionListener(e -> showImportMenu());

        header.add(title, BorderLayout.WEST);
        header.add(importButton, BorderLayout.EAST);
        return header;
    }

    private JComponent buildContent() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        JPanel topControls = new JPanel();
        topControls.setLayout(new BoxLayout(topControls, BoxLayout.Y_AXIS));

        JComponent toolbar = buildToolbar();
        toolbar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton performanceButton = new JButton("Performance");
        performanceButton.addActionListener(e -> showPerformanceDashboard());

        JPanel performanceRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        performanceRow.add(performanceButton);
        performanceRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        topControls.add(toolbar);
        topControls.add(performanceRow);

        wrapper.add(topControls, BorderLayout.NORTH);

        emptyLabel.setForeground(Color.GRAY);
        content.add(emptyLabel, EMPTY_CARD);

        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(GameTableModel.BOOKMARK_COLUMN).setMaxWidth(90);
        table.getColumnModel().getColumn(GameTableModel.NOTE_COLUMN).setPreferredWidth(240);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int viewColumn = table.columnAtPoint(e.getPoint());
                int viewRow = table.rowAtPoint(e.getPoint());
                if (viewRow < 0 || viewColumn < 0) {
                    return;
                }

                table.setRowSelectionInterval(viewRow, viewRow);
                if (viewColumn == GameTableModel.BOOKMARK_COLUMN) {
                    if (e.getClickCount() == 1) {
                        toggleBookmark();
                    }
                }
                else if (e.getClickCount() == 2) {
                    editNote();
                }
            }
        });

        content.add(new JScrollPane(table), LIST_CARD);
        cards.show(content, EMPTY_CARD);
        wrapper.add(content, BorderLayout.CENTER);
        return wrapper;
    }

    private JComponent buildToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        toolbar.add(new JLabel("Search:"));
        searchField.setToolTipText("Search by player, event, date or result");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshTable();
            }
        });
        toolbar.add(searchField);

        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> searchField.setText(""));
        toolbar.add(clearButton);

        bookmarkedOnly.addActionListener(e -> refreshTable());
        toolbar.add(bookmarkedOnly);

        JButton bookmarkButton = new JButton("Toggle Bookmark");
        bookmarkButton.addActionListener(e -> toggleBookmark());
        toolbar.add(bookmarkButton);

        JButton noteButton = new JButton("Edit Note");
        noteButton.addActionListener(e -> editNote());
        toolbar.add(noteButton);

        toolbar.add(new ReviewGamesButton(this, games, controller));

        JButton openingsButton = new JButton("Openings");
        openingsButton.addActionListener(e -> OpeningsPanel.open(this, games));
        toolbar.add(openingsButton);

        return toolbar;
    }

    /** Builds and shows the rows that match the search and bookmark filter. */
    private void refreshTable() {
        LibraryController.Snapshot snapshot =
                controller.search(games, searchField.getText(), bookmarkedOnly.isSelected());
        List<GameRow> rows = snapshot.rows();

        tableModel.setRows(rows);

        if (rows.isEmpty()) {
            emptyLabel.setText(games.isEmpty()
                    ? "Import a PGN file to see your games here."
                    : "No games match the current search or bookmark filter.");
            cards.show(content, EMPTY_CARD);
        }
        else {
            cards.show(content, LIST_CARD);
        }

        String warning = controller.loadWarning();
        warning = warning.isEmpty() ? "" : " | " + warning;
        status.setText(games.isEmpty()
                ? " No games imported" + warning
                : " " + rows.size() + " of " + games.size() + " game(s) shown | "
                        + snapshot.bookmarkedCount() + " bookmarked" + importMessage + warning);
    }

    private GameSummary selectedGame() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return tableModel.rowAt(table.convertRowIndexToModel(viewRow)).game();
    }

    private void toggleBookmark() {
        GameSummary game = selectedGame();
        if (game == null) {
            JOptionPane.showMessageDialog(this, "Select a game first.",
                    "Bookmark", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            controller.toggleBookmark(game);
            refreshTable();
        }
        catch (IOException ex) {
            showSaveError(ex);
        }
    }

    private void editNote() {
        GameSummary game = selectedGame();
        if (game == null) {
            JOptionPane.showMessageDialog(this, "Select a game first.",
                    "Note", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JTextArea area = new JTextArea(controller.noteFor(game), 10, 48);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(area);

        int choice = JOptionPane.showConfirmDialog(
                this,
                scroll,
                "Note - " + game.white() + " vs " + game.black(),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (choice == JOptionPane.OK_OPTION) {
            try {
                controller.saveNote(game, area.getText());
                refreshTable();
            }
            catch (IOException ex) {
                showSaveError(ex);
            }
        }
    }

    private void showSaveError(IOException ex) {
        JOptionPane.showMessageDialog(this,
                "Could not save your library:\n" + ex.getMessage(),
                "Save failed", JOptionPane.ERROR_MESSAGE);
    }

    private void showImportMenu() {
        String[] options = {"Local PGN File", "Lichess", "Sample Games"};

        int choice = JOptionPane.showOptionDialog(
                this,
                "Where do you want to import games from?",
                "Import Games",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == 0) {
            importGames();
        }
        else if (choice == 1) {
            String username = JOptionPane.showInputDialog(this, "Enter your Lichess username");
            if (username == null) {
                return;
            }
            if (username.isBlank()) {
                showImportError("Enter a Lichess username.");
                return;
            }
            runImport("Lichess", () -> ImportLiChess.importGames(username));
        }
        else if (choice == 2) {
            runImport("sample games", () -> {
                try (InputStream sample = HomePage.class.getResourceAsStream("/sample-games.pgn")) {
                    if (sample == null) {
                        throw new IOException("The bundled sample PGN is missing.");
                    }
                    return PgnParser.parse(new String(sample.readAllBytes(), StandardCharsets.UTF_8));
                }
            });
        }
    }

    private void importGames() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Import games");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PGN files (*.pgn)", "pgn"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        runImport(file.getName(), () -> PgnParser.parse(Files.readString(file.toPath())));
    }

    private void addImportedGames(List<GameSummary> imported, String source) {
        if (imported.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No games found in " + source,
                    "Import", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int added = appendNewGames(games, imported);
        int duplicates = imported.size() - added;
        importMessage = " (+" + added + " from " + source + ", " + duplicates + " duplicates skipped)";
    }

    static int appendNewGames(List<GameSummary> games, List<GameSummary> imported) {
        Set<String> seenKeys = new HashSet<>();
        for (GameSummary game : games) {
            seenKeys.add(LibraryStore.keyFor(game));
        }
        int previousSize = games.size();
        for (GameSummary game : imported) {
            if (seenKeys.add(LibraryStore.keyFor(game))) {
                games.add(game);
            }
        }
        return games.size() - previousSize;
    }

    private void runImport(String source, Callable<List<GameSummary>> loadGames) {
        importButton.setEnabled(false);
        status.setText(" Importing from " + source + "...");
        new SwingWorker<List<GameSummary>, Void>() {
            @Override
            protected List<GameSummary> doInBackground() throws Exception {
                return loadGames.call();
            }

            @Override
            protected void done() {
                try {
                    addImportedGames(get(), source);
                    try{gameStore.save(games);}
                    catch (IOException ex){
                        JOptionPane.showMessageDialog(
                            HomePage.this,
                            "Games were imported, but could not be saved.\n"
                                    + ex.getMessage(),
                            "Save failed",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
                catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
                catch (ExecutionException ex) {
                    showImportError(source + " — " + ex.getCause().getMessage());
                }
                finally {
                    importButton.setEnabled(true);
                    refreshTable();
                }
            }
        }.execute();
    }

    private void showImportError(String message) {
        JOptionPane.showMessageDialog(this, message, "Import failed", JOptionPane.ERROR_MESSAGE);
    }

    private void showPerformanceDashboard() {
            if (games.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Import games first to view your performance.",
                        "Performance Dashboard",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            String username = JOptionPane.showInputDialog(
                    this,
                    "Enter the username to analyze:",
                    "Performance Dashboard",
                    JOptionPane.QUESTION_MESSAGE
            );

            if (username == null || username.isBlank()) {
                return;
            }

            PerformanceViewModel viewModel = new PerformanceViewModel();
            PerformancePresenter presenter = new PerformancePresenter(viewModel);

            PerformanceInteractor interactor = new PerformanceInteractor(
                    new PerformanceCalculator(),
                    presenter
            );

            PerformanceController controller =
                    new PerformanceController(interactor);

            PerformanceDashboardPanel dashboard =
                    new PerformanceDashboardPanel(controller, viewModel);

            try {
                dashboard.setGames(games, username.strip());
            }
            catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not calculate performance statistics:\n" + ex.getMessage(),
                        "Performance Dashboard",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            JDialog dialog = new JDialog(
                    this,
                    "CHAD - Performance Dashboard",
                    true
            );

            dialog.setSize(1050, 580);
            dialog.setLocationRelativeTo(this);
            dialog.setContentPane(dashboard);
            dialog.setVisible(true);
        }
}
