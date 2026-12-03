package interface_adapter;

import entity.GameSummary;
import java.util.List;

public record DeleteViewModel(List<GameSummary> games, boolean deleted, String message) {
    public DeleteViewModel {
        games = List.copyOf(games);
    }
}
