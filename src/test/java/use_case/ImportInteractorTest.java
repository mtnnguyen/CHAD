package use_case;

import data_access.GameImportSource;
import data_access.GameStore;
import data_access.LibraryStore;
import data_access.PgnParser;
import entity.GameSummary;
import interface_adapter.ImportController;
import interface_adapter.ImportPresenter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImportInteractorTest {
    @TempDir
    Path directory;

    private final String pgn = "[Result \"1-0\"]\n\n1. e4 1-0";
    private final List<GameSummary> incoming = PgnParser.parse(pgn);

    private static class MemoryRepository implements GameRepository {
        List<GameSummary> saved = List.of();
        int saves;
        boolean failSave;

        @Override
        public List<GameSummary> load() {
            return saved;
        }

        @Override
        public void save(List<GameSummary> games) throws IOException {
            saves++;
            if (failSave) {
                throw new IOException("Disk full");
            }
            saved = List.copyOf(games);
        }
    }

    private ImportSourceGateway source(List<GameSummary> games) {
        return new ImportSourceGateway() {
            @Override
            public List<GameSummary> load(ImportRequestModel.Source source, String location) throws IOException {
                if (games == null) {
                    throw new IOException("API unavailable");
                }
                return games;
            }

            @Override
            public String keyFor(GameSummary game) {
                return LibraryStore.keyFor(game);
            }
        };
    }

    private ImportRequestModel request(List<GameSummary> games) {
        return new ImportRequestModel(ImportRequestModel.Source.LICHESS, "Adam", games);
    }

    @Test
    void skipsDuplicatesWithinBatchAndAcrossImportsWithoutMutatingInput() throws Exception {
        var sameGame = PgnParser.parse(pgn.replace("1. e4", "1.   e4"));
        MemoryRepository repository = new MemoryRepository();
        ImportInteractor interactor = new ImportInteractor(
                source(List.of(incoming.get(0), sameGame.get(0))), repository);
        List<GameSummary> original = new ArrayList<>();

        var first = interactor.execute(request(original));
        assertEquals(1, first.added());
        assertEquals(1, first.duplicates());
        assertEquals(incoming, first.games());
        assertTrue(original.isEmpty());
        var second = interactor.execute(request(first.games()));
        assertEquals(0, second.added());
        assertEquals(2, second.duplicates());
        assertEquals(incoming, repository.saved);
    }

    @Test
    void persistsWholeLibraryIncludingExistingGames() throws Exception {
        var existing = PgnParser.parse("[Result \"*\"]\n\n1. d4 *");
        MemoryRepository repository = new MemoryRepository();
        var result = new ImportInteractor(source(incoming), repository).execute(request(existing));
        assertEquals(List.of(existing.get(0), incoming.get(0)), repository.saved);
        assertEquals(repository.saved, result.games());
    }

    @Test
    void loadFailureLeavesLibraryUntouchedAndDoesNotSave() throws Exception {
        MemoryRepository repository = new MemoryRepository();
        var result = new ImportInteractor(source(null), repository).execute(request(incoming));
        assertEquals(incoming, result.games());
        assertEquals("API unavailable", result.importError());
        assertEquals(0, repository.saves);
    }

    @Test
    void emptyImportDoesNotWriteOverSavedLibrary() throws Exception {
        MemoryRepository repository = new MemoryRepository();
        var result = new ImportInteractor(source(List.of()), repository).execute(request(incoming));
        assertEquals(incoming, result.games());
        assertEquals(0, result.imported());
        assertEquals(0, repository.saves);
    }

    @Test
    void failedSaveKeepsImportedGamesForSessionAndPresentsWarning() throws Exception {
        MemoryRepository repository = new MemoryRepository();
        repository.failSave = true;
        ImportController controller = new ImportController(
                new ImportInteractor(source(incoming), repository), new ImportPresenter());
        var result = controller.importLichess("Adam", List.of());
        assertEquals(incoming, result.games());
        assertEquals("Save failed", result.title());
        assertTrue(result.error());
        assertTrue(result.message().contains("Disk full"));
        assertTrue(result.status().contains("+1 from Lichess"));
    }

    @Test
    void localImportThroughControllerSurvivesReopeningRepository() throws Exception {
        Path source = directory.resolve("incoming.pgn");
        Path library = directory.resolve("games.pgn");
        Files.writeString(source, pgn);
        ImportController controller = new ImportController(
                new ImportInteractor(new GameImportSource(), new GameStore(library)), new ImportPresenter());

        var result = controller.importFile(source.toString(), "incoming.pgn", List.of());

        assertEquals(incoming, result.games());
        assertEquals(incoming, new GameStore(library).load());
        assertEquals(incoming, controller.loadSavedGames());
        assertFalse(result.error());
        assertEquals("", result.message());
    }

    @Test
    void bundledSampleUsesSameImportPipeline() throws Exception {
        ImportController controller = new ImportController(
                new ImportInteractor(new GameImportSource(), new GameStore(directory.resolve("games.pgn"))),
                new ImportPresenter());
        var result = controller.importSample(List.of());
        assertEquals(3, result.games().size());
        assertEquals(result.games(), controller.loadSavedGames());
    }

    @Test
    void malformedLocalPgnIsPresentedAsImportFailureWithoutSaving() throws Exception {
        Path source = directory.resolve("bad.pgn");
        Files.writeString(source, "invalid PGN");
        MemoryRepository repository = new MemoryRepository();
        ImportController controller = new ImportController(
                new ImportInteractor(new GameImportSource(), repository), new ImportPresenter());
        var result = controller.importFile(source.toString(), "bad.pgn", incoming);
        assertTrue(result.error());
        assertEquals("Import failed", result.title());
        assertEquals(incoming, result.games());
        assertEquals(0, repository.saves);
    }
}
