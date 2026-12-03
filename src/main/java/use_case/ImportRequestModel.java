package use_case;

import entity.GameSummary;
import java.util.List;

public record ImportRequestModel(Source source, String location, List<GameSummary> games) {
    public enum Source { LOCAL_FILE, LICHESS, SAMPLE }

    public ImportRequestModel {
        games = List.copyOf(games);
    }
}
