package view;

import data_access.GameStore;
import entity.GameSummary;
import demo.OfflineDemo;
import use_case.GameSearch;
import use_case.ReviewFilter;
import data_access.ImportLiChess;
import data_access.LibraryStore;
import data_access.PgnParser;
import data_access.GameStore;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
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

public class HomePage extends JFrame {

    private static final String EMPTY_CARD = "empty";
    private static final String LIST_CARD = "list";

    private final List<GameSummary> games = new ArrayList<>();
    private final JButton importButton = new JButton("Import Games");
    private final LibraryStore library = new LibraryStore();
    private final GameTableModel tableModel = new GameTableModel();
    private final GameStore gameStore = new GameStore();
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JLabel emptyLabel = new JLabel("Import a PGN file to see your games here.", SwingConstants.CENTER);
    private final JLabel status = new JLabel(" No games imported");
    private final JTextField searchField = new JTextField(22);
    private final JCheckBox bookmarkedOnly = new JCheckBox("Bookmarked only");
    private final String loadWarning = library.loadWarning();
    private JTable table;
    private String importMessage = "";

    public HomePage() {
        super("Chess Game Analyzer");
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
            importButton.setEnabled(false);
            JOptionPane.showMessageDialog(
                    this,
                    "Could not load saved games.\n" + ex.getMessage(),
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
        wrapper.add(buildToolbar(), BorderLayout.NORTH);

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

        JButton reviewButton = new JButton("Review Games");
        reviewButton.addActionListener(e -> showReviewGames());
        toolbar.add(reviewButton);

        return toolbar;
    }

    /** Builds and shows the rows that match the search and bookmark filter. */
    private void refreshTable() {
        List<GameSummary> matchingGames = GameSearch.filter(games, searchField.getText());
        List<GameRow> rows = new ArrayList<>();

        for (GameSummary game : matchingGames) {
            boolean bookmarked = library.isBookmarked(game);
            if (bookmarkedOnly.isSelected() && !bookmarked) {
                continue;
            }
            rows.add(new GameRow(game, bookmarked, library.noteFor(game)));
        }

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

        int bookmarkCount = 0;
        for (GameSummary game : games) {
            if (library.isBookmarked(game)) {
                bookmarkCount++;
            }
        }

        String warning = loadWarning.isEmpty() ? "" : " | " + loadWarning;
        status.setText(games.isEmpty()
                ? " No games imported" + warning
                : " " + rows.size() + " of " + games.size() + " game(s) shown | "
                        + bookmarkCount + " bookmarked" + importMessage + warning);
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
            library.setBookmarked(game, !library.isBookmarked(game));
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

        JTextArea area = new JTextArea(library.noteFor(game), 10, 48);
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
                library.setNote(game, area.getText());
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
        String[] options = {"Local PGN File", "Lichess", "Sample Games", "Offline Demo"};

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
        else if (choice == 3) {
            runImport("offline demo (review username: Adam)", OfflineDemo::loadGames);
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

    private void showReviewGames() {
        if (games.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Import games first before reviewing.",
                    "Review Games", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String username = JOptionPane.showInputDialog(
                this,
                "Enter username to review:",
                "Review Games",
                JOptionPane.QUESTION_MESSAGE);

        if (username == null || username.isBlank()) {
            return;
        }

        String trimmed = username.strip();
        List<GameSummary> reviewGames = ReviewFilter.gamesToReview(games, trimmed);

        if (reviewGames.isEmpty()) {
            JOptionPane.showMessageDialog(this,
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

        JDialog dialog = new JDialog(this, "Games to Review - " + trimmed, true);
        dialog.setSize(800, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.add(new JScrollPane(reviewTable), BorderLayout.CENTER);
        dialog.setVisible(true);
    }
}
