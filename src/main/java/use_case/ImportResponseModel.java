package use_case;

import entity.GameSummary;
import java.util.List;

public record ImportResponseModel(List<GameSummary> games, int imported, int added,
                                  int duplicates, String importError, String saveError) {
    public ImportResponseModel {
        games = List.copyOf(games);
    }
}
