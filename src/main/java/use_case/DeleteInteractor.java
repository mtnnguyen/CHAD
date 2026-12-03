package use_case;

import entity.GameSummary;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class DeleteInteractor implements DeleteInputBoundary {
    private final GameRepository repository;

    public DeleteInteractor(GameRepository repository) {
        this.repository = repository;
    }

    @Override
    public DeleteResponseModel execute(DeleteRequestModel request) {
        if (request.selectedGames().isEmpty()) {
            return new DeleteResponseModel(request.games(), false, "Select a game first.");
        }
        List<GameSummary> remaining = new ArrayList<>(request.games());
        for (GameSummary selected : new java.util.LinkedHashSet<>(request.selectedGames())) {
            if (!remaining.remove(selected)) {
                return new DeleteResponseModel(request.games(), false,
                        "A selected game is no longer in the library. Select the games again.");
            }
        }
        try {
            repository.save(remaining);
        }
        catch (IOException ex) {
            String reason = ex.getMessage() == null ? "Could not write the library." : ex.getMessage();
            return new DeleteResponseModel(request.games(), false,
                    "The selected games were not deleted because the library could not be saved.\n" + reason);
        }
        return new DeleteResponseModel(remaining, true, "");
    }
}
