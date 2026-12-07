package view;

import entity.GameSummary;
import interface_adapter.DeleteController;
import interface_adapter.DeleteViewModel;
import interface_adapter.GameRow;
import interface_adapter.ImportController;
import interface_adapter.ImportViewModel;
import interface_adapter.LibraryController;
import interface_adapter.LibraryViewModel;
import interface_adapter.OpeningsController;
import interface_adapter.OpeningsViewModel;
import interface_adapter.PerformanceController;
import interface_adapter.PerformanceViewModel;
import interface_adapter.ReviewGamesController;
import interface_adapter.ReviewGamesViewModel;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;

public class HomePage extends JFrame {

    private static final String EMPTY_CARD = "empty";
    private static final String LIST_CARD = "list";

    private final List<GameSummary> games = new ArrayList<>();
    private final LibraryController controller;
    private final LibraryViewModel libraryViewModel;
    private final JButton importButton = new JButton("Import Games");
    private final GameTableModel tableModel = new GameTableModel();
    private final ImportController importController;
    private final OpeningsController openingsController;
    private final OpeningsViewModel openingsViewModel;
    private final ReviewGamesController reviewGamesController;
    private final ReviewGamesViewModel reviewGamesViewModel;
    private final PerformanceController performanceController;
    private final PerformanceViewModel performanceViewModel;
    private final DeleteController deleteController;
    private final JButton deleteButton = new JButton("Delete Selected");
    private final JButton selectAllButton = new JButton("Select All");
    private boolean libraryBusy;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JLabel emptyLabel = new JLabel(
            "Import a PGN file to see your games here.",
            SwingConstants.CENTER
    );
    private final JLabel status = new JLabel(" No games imported");
    private final JTextField searchField = new JTextField(22);
    private final JCheckBox bookmarkedOnly = new JCheckBox("Bookmarked only");
    private JTable table;
    private String importMessage = "";

    public HomePage(
            LibraryController controller,
            LibraryViewModel libraryViewModel,
            ImportController importController,
            DeleteController deleteController,
            OpeningsController openingsController,
            OpeningsViewModel openingsViewModel,
            ReviewGamesController reviewGamesController,
            ReviewGamesViewModel reviewGamesViewModel,
            PerformanceController performanceController,
            PerformanceViewModel performanceViewModel
    ) {
        super("Chess Game Analyzer");

        this.controller = controller;
        this.libraryViewModel = libraryViewModel;
        this.importController = importController;
        this.deleteController = deleteController;
        this.openingsController = openingsController;
        this.openingsViewModel = openingsViewModel;
        this.reviewGamesController = reviewGamesController;
        this.reviewGamesViewModel = reviewGamesViewModel;
        this.performanceController = performanceController;
        this.performanceViewModel = performanceViewModel;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 650);
        setMinimumSize(new Dimension(900, 500));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BACKGROUND);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);

        status.setBorder(
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        );
        status.setOpaque(true);
        status.setBackground(UITheme.BACKGROUND);
        status.setForeground(UITheme.TEXT_MUTED);
        status.setFont(UITheme.BODY);
        add(status, BorderLayout.SOUTH);

        // Restore saved games before displaying the table.
        try {
            games.addAll(importController.loadSavedGames());
        }
        catch (IOException | IllegalArgumentException ex) {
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
        header.setBorder(
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        );
        header.setBackground(UITheme.BACKGROUND);

        JLabel title = new JLabel("Chess Game Analyzer");
        title.setFont(UITheme.PAGE_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        importButton.addActionListener(e -> showImportMenu());
        UITheme.styleButton(importButton);

        header.add(title, BorderLayout.WEST);
        header.add(importButton, BorderLayout.EAST);

        return header;
    }

    private JComponent buildContent() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(
                BorderFactory.createEmptyBorder(0, 16, 0, 16)
        );
        wrapper.setBackground(UITheme.BACKGROUND);
        content.setBackground(UITheme.BACKGROUND);

        JPanel topControls = new JPanel();
        topControls.setOpaque(false);
        topControls.setLayout(
                new BoxLayout(topControls, BoxLayout.Y_AXIS)
        );

        JComponent toolbar = buildToolbar();
        toolbar.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Recalculate the wrapped toolbar height on resize.
        toolbar.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                SwingUtilities.invokeLater(topControls::revalidate);
            }
        });

        topControls.add(toolbar);
        wrapper.add(topControls, BorderLayout.NORTH);

        emptyLabel.setForeground(UITheme.TEXT_MUTED);
        emptyLabel.setFont(UITheme.BODY);
        content.add(emptyLabel, EMPTY_CARD);

        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(
                ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
        );
        table.getSelectionModel().addListSelectionListener(
                e -> updateSelectAllButton()
        );
        table.setToolTipText(
                "Ctrl-click to select individual games; "
                        + "Shift-click to select a range; Ctrl+A selects all."
        );
        table.setFillsViewportHeight(true);

        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel()
                .getColumn(GameTableModel.BOOKMARK_COLUMN)
                .setMaxWidth(90);
        table.getColumnModel()
                .getColumn(GameTableModel.NOTE_COLUMN)
                .setPreferredWidth(240);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int viewColumn = table.columnAtPoint(e.getPoint());
                int viewRow = table.rowAtPoint(e.getPoint());

                if (viewRow < 0 || viewColumn < 0) {
                    return;
                }

                if (e.isControlDown() || e.isShiftDown()) {
                    return;
                }

                if (table.convertColumnIndexToModel(viewColumn)
                        == GameTableModel.BOOKMARK_COLUMN) {
                    if (e.getClickCount() == 1) {
                        toggleBookmark();
                    }
                }
                else if (e.getClickCount() == 2) {
                    editNote();
                }
            }
        });

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createEmptyBorder());
        tableScroll.getViewport().setBackground(
                UITheme.TABLE_BACKGROUND
        );

        content.add(tableScroll, LIST_CARD);
        cards.show(content, EMPTY_CARD);
        wrapper.add(content, BorderLayout.CENTER);

        return wrapper;
    }

    private JComponent buildToolbar() {
        JPanel toolbar = new JPanel(new GridLayout(3, 1, 0, 14));
        JPanel searchRow = new JPanel(new BorderLayout(16, 0));
        JPanel filters = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 0)
        );
        JPanel actions = new JPanel(new GridLayout(1, 4, 40, 0));
        JPanel analysis = new JPanel(new GridLayout(1, 4, 40, 0));

        toolbar.add(searchRow);
        toolbar.add(actions);
        toolbar.add(analysis);

        searchRow.add(filters, BorderLayout.EAST);
        toolbar.setBorder(
                BorderFactory.createEmptyBorder(8, 0, 20, 0)
        );

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setForeground(UITheme.TEXT_PRIMARY);
        searchLabel.setFont(UITheme.BODY);
        searchRow.add(searchLabel, BorderLayout.WEST);

        searchField.setToolTipText(
                "Search by player, event, date or result"
        );
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {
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
                }
        );

        searchRow.add(searchField, BorderLayout.CENTER);

        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(
                e -> searchField.setText("")
        );
        filters.add(clearButton);

        bookmarkedOnly.addActionListener(
                e -> refreshTable()
        );
        filters.add(bookmarkedOnly);

        selectAllButton.setToolTipText(
                "Select or deselect all currently displayed games"
        );
        selectAllButton.addActionListener(e -> {
            if (table.getSelectedRowCount() == table.getRowCount()) {
                table.clearSelection();
            }
            else {
                table.selectAll();
            }
        });
        actions.add(selectAllButton);

        JButton bookmarkButton = new JButton("Toggle Bookmark");
        bookmarkButton.addActionListener(
                e -> toggleBookmark()
        );
        actions.add(bookmarkButton);

        JButton noteButton = new JButton("Edit Note");
        noteButton.addActionListener(e -> editNote());
        actions.add(noteButton);

        analysis.add(
                new ReviewGamesButton(
                        this,
                        games,
                        reviewGamesController,
                        reviewGamesViewModel
                )
        );

        JButton openingsButton = new JButton("Openings");
        openingsButton.addActionListener(
                e -> OpeningsPanel.open(
                        this,
                        games,
                        openingsController,
                        openingsViewModel
                )
        );
        analysis.add(openingsButton);

        JButton performanceButton = new JButton("Performance");
        performanceButton.addActionListener(
                e -> showPerformanceDashboard()
        );
        analysis.add(performanceButton);
        analysis.add(Box.createHorizontalGlue());

        deleteButton.addActionListener(
                e -> deleteSelectedGame()
        );
        actions.add(deleteButton);

        toolbar.setOpaque(false);
        searchRow.setOpaque(false);
        filters.setOpaque(false);
        actions.setOpaque(false);
        analysis.setOpaque(false);

        searchField.setBackground(UITheme.CARD_BACKGROUND);
        searchField.setForeground(UITheme.TEXT_PRIMARY);
        searchField.setCaretColor(UITheme.TEXT_PRIMARY);
        searchField.setFont(UITheme.BODY);

        bookmarkedOnly.setOpaque(false);
        bookmarkedOnly.setForeground(UITheme.TEXT_PRIMARY);
        bookmarkedOnly.setFont(UITheme.BODY);

        for (Component component : actions.getComponents()) {
            if (component instanceof JButton button) {
                UITheme.styleButton(button);
            }
        }

        for (Component component : analysis.getComponents()) {
            if (component instanceof JButton button) {
                UITheme.styleButton(button);
            }
        }

        UITheme.styleButton(clearButton);

        return toolbar;
    }

    private void updateSelectAllButton() {
        boolean hasRows = table.getRowCount() > 0;
        selectAllButton.setEnabled(hasRows);

        selectAllButton.setText(
                hasRows
                        && table.getSelectedRowCount() == table.getRowCount()
                        ? "Deselect All"
                        : "Select All"
        );
    }

    /** Builds and shows the matching library rows. */
    private void refreshTable() {
        controller.search(games, searchField.getText(), bookmarkedOnly.isSelected());
        List<GameRow> rows = libraryViewModel.getRows();

        tableModel.setRows(rows);
        updateSelectAllButton();

        if (rows.isEmpty()) {
            emptyLabel.setText(
                    games.isEmpty()
                            ? "Import a PGN file to see your games here."
                            : "No games match the current search or bookmark filter."
            );
            cards.show(content, EMPTY_CARD);
        }
        else {
            cards.show(content, LIST_CARD);
        }

        controller.loadWarning();
        String warning = libraryViewModel.getWarning();
        warning = warning.isEmpty() ? "" : " | " + warning;

        status.setText(
                games.isEmpty()
                        ? " No games imported" + warning
                        : " " + rows.size() + " of "
                        + games.size() + " game(s) shown | "
                        + libraryViewModel.getBookmarkedCount()
                        + " bookmarked" + importMessage + warning
        );
    }

    private GameSummary selectedGame() {
        int viewRow = table.getSelectedRow();

        if (viewRow < 0) {
            return null;
        }

        return tableModel.rowAt(
                table.convertRowIndexToModel(viewRow)
        ).game();
    }

    private void toggleBookmark() {
        GameSummary game = selectedGame();

        if (game == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a game first.",
                    "Bookmark",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        controller.toggleBookmark(game);
        if (showSaveErrorIfAny()) {
            return;
        }
        refreshTable();
    }

    private void setLibraryBusy(boolean busy) {
        libraryBusy = busy;
        importButton.setEnabled(!busy);
        deleteButton.setEnabled(!busy);
    }

    private void deleteSelectedGame() {
        if (libraryBusy) {
            return;
        }

        List<GameSummary> selected = new ArrayList<>();

        for (int viewRow : table.getSelectedRows()) {
            selected.add(
                    tableModel.rowAt(
                            table.convertRowIndexToModel(viewRow)
                    ).game()
            );
        }

        if (selected.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a game first.",
                    "Delete Game",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete " + selected.size()
                        + " selected game(s) from your local library?"
                        + "\nBookmarks and notes will be kept if you import them again.",
                "Delete Games",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        List<GameSummary> snapshot = List.copyOf(games);
        setLibraryBusy(true);
        status.setText(" Deleting game...");

        new SwingWorker<DeleteViewModel, Void>() {
            @Override
            protected DeleteViewModel doInBackground() {
                return deleteController.deleteSelected(
                        snapshot,
                        selected
                );
            }

            @Override
            protected void done() {
                try {
                    DeleteViewModel result = get();

                    if (result.deleted()) {
                        games.clear();
                        games.addAll(result.games());
                        importMessage = " | " + result.message();
                    }
                    else {
                        JOptionPane.showMessageDialog(
                                HomePage.this,
                                result.message(),
                                "Delete failed",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
                catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
                catch (ExecutionException ex) {
                    JOptionPane.showMessageDialog(
                            HomePage.this,
                            ex.getCause().getMessage(),
                            "Delete failed",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
                finally {
                    setLibraryBusy(false);
                    refreshTable();
                }
            }
        }.execute();
    }

    private void editNote() {
        GameSummary game = selectedGame();

        if (game == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a game first.",
                    "Note",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        controller.loadNote(game);
        JTextArea area = new JTextArea(libraryViewModel.getNote(), 10, 48);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(area);

        int choice = JOptionPane.showConfirmDialog(
                this,
                scroll,
                "Note - " + game.white() + " vs " + game.black(),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (choice == JOptionPane.OK_OPTION) {
            controller.saveNote(game, area.getText());
            if (!showSaveErrorIfAny()) {
                refreshTable();
            }
        }
    }

    /** Shows the last save error, if there was one, and reports whether it did. */
    private boolean showSaveErrorIfAny() {
        String error = libraryViewModel.getSaveError();
        if (error.isEmpty()) {
            return false;
        }
        JOptionPane.showMessageDialog(this, error, "Save failed", JOptionPane.ERROR_MESSAGE);
        return true;
    }

    private void showImportMenu() {
        String[] options = {
                "Local PGN File",
                "Lichess",
                "Sample Games"
        };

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
            String username = JOptionPane.showInputDialog(
                    this,
                    "Enter your Lichess username"
            );

            if (username == null) {
                return;
            }

            if (username.isBlank()) {
                showImportError("Enter a Lichess username.");
                return;
            }

            List<GameSummary> snapshot = List.copyOf(games);
            runImport(
                    "Lichess",
                    () -> importController.importLichess(
                            username,
                            snapshot
                    )
            );
        }
        else if (choice == 2) {
            List<GameSummary> snapshot = List.copyOf(games);
            runImport(
                    "sample games",
                    () -> importController.importSample(snapshot)
            );
        }
    }

    private void importGames() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Import games");
        chooser.setFileFilter(
                new javax.swing.filechooser.FileNameExtensionFilter(
                        "PGN files (*.pgn)",
                        "pgn"
                )
        );

        if (chooser.showOpenDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        List<GameSummary> snapshot = List.copyOf(games);

        runImport(
                file.getName(),
                () -> importController.importFile(
                        file.getPath(),
                        file.getName(),
                        snapshot
                )
        );
    }

    private void runImport(
            String source,
            Callable<ImportViewModel> importGames
    ) {
        if (libraryBusy) {
            return;
        }

        setLibraryBusy(true);
        status.setText(" Importing from " + source + "...");

        new SwingWorker<ImportViewModel, Void>() {
            @Override
            protected ImportViewModel doInBackground()
                    throws Exception {
                return importGames.call();
            }

            @Override
            protected void done() {
                try {
                    ImportViewModel result = get();
                    games.clear();
                    games.addAll(result.games());

                    if (!result.status().isEmpty()) {
                        importMessage = result.status();
                    }

                    if (!result.message().isEmpty()) {
                        JOptionPane.showMessageDialog(
                                HomePage.this,
                                result.message(),
                                result.title(),
                                result.error()
                                        ? JOptionPane.ERROR_MESSAGE
                                        : JOptionPane.INFORMATION_MESSAGE
                        );
                    }
                }
                catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
                catch (ExecutionException ex) {
                    showImportError(
                            source + " — "
                                    + ex.getCause().getMessage()
                    );
                }
                finally {
                    setLibraryBusy(false);
                    refreshTable();
                }
            }
        }.execute();
    }

    private void showImportError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Import failed",
                JOptionPane.ERROR_MESSAGE
        );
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

        // Dependencies are injected from Main.java.
        PerformanceDashboardPanel dashboard =
                new PerformanceDashboardPanel(
                        performanceController,
                        performanceViewModel
                );

        try {
            dashboard.setGames(games, username.strip());
        }
        catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not calculate performance statistics:\n"
                            + ex.getMessage(),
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
