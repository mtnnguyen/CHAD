package data_access;

import entity.GameSummary;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;


public class GameStore implements use_case.GameRepository {
    private final Path file;
    private boolean backupBeforeSave;
    private final PgnWriter writer;

    @FunctionalInterface
    interface PgnWriter {
        void write(Path destination, String pgn) throws IOException;
    }

    public GameStore() {
        this(Path.of(System.getProperty("user.home"), ".chad", "games.pgn"));
    }

    public GameStore(Path file) {
        this(file, (destination, pgn) -> Files.writeString(destination, pgn));
    }

    GameStore(Path file, PgnWriter writer) {
        this.file = file.toAbsolutePath();
        this.writer = writer;
    }

    public void save(List<GameSummary> games) throws IOException {
        StringBuilder pgn = new StringBuilder();

        for (GameSummary game : games) {
            pgn.append(game.pgn());
            pgn.append("\n\n");
        }

        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), "games-", ".tmp");
        try {
            writer.write(temporary, pgn.toString());
            if (backupBeforeSave) {
                // Keep the unreadable library before allowing a fresh imported library to replace it.
                Path backup = Files.createTempFile(file.getParent(), "games-recovery-", ".pgn");
                Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
                backupBeforeSave = false;
            }
            // If atomic replacement is unsupported, fail safely instead of truncating the old file.
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        }
        finally {
            Files.deleteIfExists(temporary);
        }
    }

    public List<GameSummary> load() throws IOException {
        if (!Files.exists(file)) {
            return List.of();
        }

        try {
            String pgn = Files.readString(file);
            List<GameSummary> games = PgnParser.parse(pgn);
            backupBeforeSave = false;
            return games;
        }
        catch (IOException | IllegalArgumentException ex) {
            backupBeforeSave = true;
            throw ex;
        }
    }

}
