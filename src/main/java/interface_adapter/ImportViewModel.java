package interface_adapter;

import entity.GameSummary;
import java.util.List;

public record ImportViewModel(List<GameSummary> games, String status,
                              String message, String title, boolean error) {
    public ImportViewModel {
        games = List.copyOf(games);
    }
}
