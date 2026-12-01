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
}
