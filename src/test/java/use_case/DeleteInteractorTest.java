package use_case;

import data_access.GameStore;
import data_access.PgnParser;
import entity.GameSummary;
import interface_adapter.DeleteController;
import interface_adapter.DeletePresenter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DeleteInteractorTest {
    @TempDir
    Path directory;

    private final List<GameSummary> games = PgnParser.parse(
            "[White \"Adam\"]\n[Result \"1-0\"]\n\n1. e4 1-0\n\n"
                    + "[White \"Bob\"]\n[Result \"*\"]\n\n1. d4 *");

    @Test
    void selectedGameStaysDeletedAfterReopeningWithoutMutatingInput() throws IOException {
        Path file = directory.resolve("games.pgn");
        GameStore store = new GameStore(file);
        store.save(games);
        List<GameSummary> original = new ArrayList<>(games);
        DeleteController controller = new DeleteController(new DeleteInteractor(store), new DeletePresenter());

        var result = controller.delete(original, games.get(1));

        assertTrue(result.deleted());
        assertEquals(List.of(games.get(0)), result.games());
        assertEquals(result.games(), new GameStore(file).load());
        assertEquals(games, original);
        assertEquals("Selected games deleted from your local library.", result.message());
    }

    @Test
    void deletingLastGamePersistsEmptyLibrary() throws IOException {
        Path file = directory.resolve("games.pgn");
        GameStore store = new GameStore(file);
        List<GameSummary> oneGame = List.of(games.get(0));
        store.save(oneGame);

        var result = new DeleteInteractor(store).execute(new DeleteRequestModel(oneGame, oneGame.get(0)));

        assertTrue(result.deleted());
        assertTrue(result.games().isEmpty());
        assertTrue(new GameStore(file).load().isEmpty());
    }

    @Test
    void failedSaveRetainsGameAndReportsFailure() {
        GameRepository failing = new GameRepository() {
            @Override
            public List<GameSummary> load() {
                return games;
            }

            @Override
            public void save(List<GameSummary> remaining) throws IOException {
                assertEquals(List.of(games.get(1)), remaining);
                throw new IOException("Disk full");
            }
        };
        var result = new DeleteController(new DeleteInteractor(failing), new DeletePresenter())
                .delete(games, games.get(0));

        assertFalse(result.deleted());
        assertEquals(games, result.games());
        assertTrue(result.message().contains("Disk full"));
    }

    @Test
    void missingSelectionDoesNotSave() {
        assertRejectedWithoutSave(null);
    }

    @Test
    void deletingAllSelectedGamesPersistsEmptyLibrary() throws IOException {
        Path file = directory.resolve("all.pgn");
        GameStore store = new GameStore(file);
        store.save(games);
        var result = new DeleteController(new DeleteInteractor(store), new DeletePresenter())
                .deleteSelected(games, games);
        assertTrue(result.deleted());
        assertTrue(result.games().isEmpty());
        assertTrue(new GameStore(file).load().isEmpty());
    }

    @Test
    void failedBatchSaveKeepsAllGames() {
        GameRepository repository = new GameRepository() {
            public List<GameSummary> load() {
                return games;
            }

            public void save(List<GameSummary> remaining) throws IOException {
                assertTrue(remaining.isEmpty());
                throw new IOException("Disk full");
            }
        };
        var result = new DeleteInteractor(repository).execute(new DeleteRequestModel(games, games));
        assertFalse(result.deleted());
        assertEquals(games, result.games());
    }

    @Test
    void gameNoLongerInLibraryDoesNotSave() {
        GameSummary absent = PgnParser.parse("[Result \"0-1\"]\n\n1. c4 0-1").get(0);
        assertRejectedWithoutSave(absent);
    }

    private void assertRejectedWithoutSave(GameSummary selected) {
        GameRepository repository = new GameRepository() {
            @Override
            public List<GameSummary> load() {
                return games;
            }

            @Override
            public void save(List<GameSummary> remaining) {
                fail("An invalid deletion must not save the library");
            }
        };
        var result = new DeleteInteractor(repository).execute(new DeleteRequestModel(games, selected));
        assertFalse(result.deleted());
        assertEquals(games, result.games());
        assertFalse(result.error().isBlank());
    }
}
