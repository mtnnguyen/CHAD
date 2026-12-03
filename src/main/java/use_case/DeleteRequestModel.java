package use_case;

import entity.GameSummary;
import java.util.List;

public record DeleteRequestModel(List<GameSummary> games, List<GameSummary> selectedGames) {
    public DeleteRequestModel {
        games = List.copyOf(games);
        selectedGames = List.copyOf(selectedGames);
    }

    public DeleteRequestModel(List<GameSummary> games, GameSummary selected) {
        this(games, selected == null ? List.of() : List.of(selected));
    }
}
