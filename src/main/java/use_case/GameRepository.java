package use_case;

import entity.GameSummary;
import java.io.IOException;
import java.util.List;

public interface GameRepository {
    List<GameSummary> load() throws IOException;
    void save(List<GameSummary> games) throws IOException;
}
