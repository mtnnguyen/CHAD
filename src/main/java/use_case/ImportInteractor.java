package use_case;

import entity.GameSummary;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ImportInteractor implements ImportInputBoundary {
    private final ImportSourceGateway source;
    private final GameRepository repository;

    public ImportInteractor(ImportSourceGateway source, GameRepository repository) {
        this.source = source;
        this.repository = repository;
    }

    @Override
    public List<GameSummary> loadSavedGames() throws IOException {
        return repository.load();
    }

    @Override
    public ImportResponseModel execute(ImportRequestModel request) throws InterruptedException {
        List<GameSummary> incoming;
        try {
            incoming = source.load(request.source(), request.location());
        }
        catch (IOException | IllegalArgumentException ex) {
            return new ImportResponseModel(request.games(), 0, 0, 0, message(ex), "");
        }
        if (incoming.isEmpty()) {
            return new ImportResponseModel(request.games(), 0, 0, 0, "", "");
        }
        List<GameSummary> updated = new ArrayList<>(request.games());
        Set<String> seen = new HashSet<>();
        for (GameSummary game : updated) {
            seen.add(source.keyFor(game));
        }
        for (GameSummary game : incoming) {
            if (seen.add(source.keyFor(game))) {
                updated.add(game);
            }
        }
        int added = updated.size() - request.games().size();
        String saveError = "";
        try {
            repository.save(updated);
        }
        catch (IOException ex) {
            saveError = message(ex);
        }
        return new ImportResponseModel(updated, incoming.size(), added,
                incoming.size() - added, "", saveError);
    }

    private String message(Exception ex) {
        return ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
    }
}
