package data_access;

import entity.GameSummary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameStoreTest {
    @TempDir
    Path directory;

    private List<GameSummary> sampleGames() {
        return PgnParser.parse("""
                [Event "Café tournament"]
                [Date "2026.11.30"]
                [White "Adam"]
                [Black "Bob"]
                [Result "1-0"]
                [WhiteRatingDiff "+8"]
                [BlackRatingDiff "-8"]
                [TimeControl "180+2"]

                1. e4 e5 1-0

                [White "Alice"]
                [Black "Adam"]
                [Result "*"]

                1. d4 d5 *
                """);
    }

    @Test
    void firstLaunchReturnsEmptyLibraryWithoutCreatingFiles() throws IOException {
        Path file = directory.resolve("missing/games.pgn");

        assertTrue(new GameStore(file).load().isEmpty());
        assertFalse(Files.exists(file.getParent()));
    }

    @Test
    void savedGamesSurviveOpeningANewStore() throws IOException {
        Path file = directory.resolve("nested/library/games.pgn");
        List<GameSummary> games = sampleGames();

        new GameStore(file).save(games);

        assertTrue(Files.isRegularFile(file));
        assertEquals(games, new GameStore(file).load());
    }

    @Test
    void savingUpdatedLibraryReplacesPreviousContentsWithoutDuplicatingGames() throws IOException {
        Path file = directory.resolve("games.pgn");
        GameStore store = new GameStore(file);
        List<GameSummary> games = sampleGames();
        store.save(games.subList(0, 1));
        store.save(games);
        store.save(games);

        assertEquals(games, new GameStore(file).load());

        store.save(games.subList(1, 2));
        assertEquals(games.subList(1, 2), new GameStore(file).load());
    }

    @Test
    void savingEmptyLibraryRemovesPreviouslySavedGames() throws IOException {
        Path file = directory.resolve("games.pgn");
        GameStore store = new GameStore(file);
        store.save(sampleGames());

        store.save(List.of());

        assertTrue(new GameStore(file).load().isEmpty());
        assertEquals("", Files.readString(file));
    }

    @Test
    void malformedSavedGamesReportErrorAndLeaveFileUntouched() throws IOException {
        Path file = directory.resolve("games.pgn");
        String invalidPgn = "This is not a PGN game.";
        Files.writeString(file, invalidPgn);

        assertThrows(IllegalArgumentException.class, () -> new GameStore(file).load());
        assertEquals(invalidPgn, Files.readString(file));
    }

    @Test
    void saveReportsAnIoErrorWhenParentIsAFile() throws IOException {
        Path parent = directory.resolve("blocked");
        Files.writeString(parent, "Keep this file");

        assertThrows(IOException.class,
                () -> new GameStore(parent.resolve("games.pgn")).save(sampleGames()));
        assertEquals("Keep this file", Files.readString(parent));
    }

    @Test
    void loadReportsAnIoErrorWhenSavePathIsADirectory() throws IOException {
        Path file = Files.createDirectory(directory.resolve("games.pgn"));

        assertThrows(IOException.class, () -> new GameStore(file).load());
        assertTrue(Files.isDirectory(file));
    }

    @Test
    void partialWriteFailurePreservesPreviousLibraryAndCleansTemporaryFile() throws IOException {
        Path file = directory.resolve("games.pgn");
        List<GameSummary> original = sampleGames().subList(0, 1);
        new GameStore(file).save(original);
        String originalText = Files.readString(file);
        GameStore failing = new GameStore(file, (destination, pgn) -> {
            Files.writeString(destination, "partial write");
            throw new IOException("Simulated disk failure");
        });

        assertThrows(IOException.class, () -> failing.save(sampleGames()));

        assertEquals(originalText, Files.readString(file));
        assertEquals(original, new GameStore(file).load());
        try (var files = Files.list(directory)) {
            assertEquals(List.of(file), files.toList());
        }
    }

    @Test
    void failedLoadAllowsNewLibraryToBeSavedAndPreservesOriginalInBackup() throws IOException {
        Path file = directory.resolve("games.pgn");
        String damaged = "Damaged library worth recovering";
        Files.writeString(file, damaged);
        GameStore store = new GameStore(file);
        assertThrows(IllegalArgumentException.class, store::load);

        store.save(sampleGames());
        store.save(sampleGames());

        assertEquals(sampleGames(), new GameStore(file).load());
        try (var files = Files.list(directory)) {
            List<Path> backups = files.filter(path -> path.getFileName().toString()
                    .startsWith("games-recovery-")).toList();
            assertEquals(1, backups.size());
            assertEquals(damaged, Files.readString(backups.get(0)));
        }
    }

    @Test
    void failedReplacementPreservesExistingDestinationAndRemovesTemporaryFile() throws IOException {
        Path file = Files.createDirectory(directory.resolve("games.pgn"));
        Path existing = file.resolve("keep.txt");
        Files.writeString(existing, "Keep me");

        assertThrows(IOException.class, () -> new GameStore(file).save(sampleGames()));

        assertEquals("Keep me", Files.readString(existing));
        try (var files = Files.list(directory)) {
            assertEquals(List.of(file), files.toList());
        }
    }
}
