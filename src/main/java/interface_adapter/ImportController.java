package interface_adapter;

import entity.GameSummary;
import use_case.ImportInputBoundary;
import use_case.ImportRequestModel;
import java.io.IOException;
import java.util.List;

public final class ImportController {
    private final ImportInputBoundary interactor;
    private final ImportPresenter presenter;

    public ImportController(ImportInputBoundary interactor, ImportPresenter presenter) {
        this.interactor = interactor;
        this.presenter = presenter;
    }

    public List<GameSummary> loadSavedGames() throws IOException {
        return interactor.loadSavedGames();
    }

    public ImportViewModel importLichess(String username, List<GameSummary> games) throws InterruptedException {
        return execute(ImportRequestModel.Source.LICHESS, username, games, "Lichess");
    }

    public ImportViewModel importFile(String path, String name, List<GameSummary> games) throws InterruptedException {
        return execute(ImportRequestModel.Source.LOCAL_FILE, path, games, name);
    }

    public ImportViewModel importSample(List<GameSummary> games) throws InterruptedException {
        return execute(ImportRequestModel.Source.SAMPLE, "", games, "sample games");
    }

    private ImportViewModel execute(ImportRequestModel.Source source, String location,
                                    List<GameSummary> games, String label) throws InterruptedException {
        return presenter.present(interactor.execute(new ImportRequestModel(source, location, games)), label);
    }
}
