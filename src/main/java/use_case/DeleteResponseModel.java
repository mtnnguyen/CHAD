package use_case;

import entity.GameSummary;
import java.util.List;

public record DeleteResponseModel(List<GameSummary> games, boolean deleted, String error) {
    public DeleteResponseModel {
        games = List.copyOf(games);
    }
}
