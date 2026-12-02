package use_case;

import entity.GameSummary;
import java.io.IOException;
import java.util.List;

public interface ImportInputBoundary {
    ImportResponseModel execute(ImportRequestModel request) throws InterruptedException;
    List<GameSummary> loadSavedGames() throws IOException;
}
