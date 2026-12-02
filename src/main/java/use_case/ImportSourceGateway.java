package use_case;

import entity.GameSummary;
import java.io.IOException;
import java.util.List;

public interface ImportSourceGateway {
    List<GameSummary> load(ImportRequestModel.Source source, String location)
            throws IOException, InterruptedException;
    String keyFor(GameSummary game);
}
