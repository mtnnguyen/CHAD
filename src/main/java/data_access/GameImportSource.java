package data_access;

import entity.GameSummary;
import use_case.ImportRequestModel;
import use_case.ImportSourceGateway;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class GameImportSource implements ImportSourceGateway {
    @Override
    public List<GameSummary> load(ImportRequestModel.Source source, String location)
            throws IOException, InterruptedException {
        return switch (source) {
            case LICHESS -> ImportLiChess.importGames(location);
            case LOCAL_FILE -> PgnParser.parse(Files.readString(Path.of(location)));
            case SAMPLE -> loadSample();
        };
    }

    private List<GameSummary> loadSample() throws IOException {
        try (InputStream sample = getClass().getResourceAsStream("/sample-games.pgn")) {
            if (sample == null) {
                throw new IOException("The bundled sample PGN is missing.");
            }
            return PgnParser.parse(new String(sample.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    @Override
    public String keyFor(GameSummary game) {
        return LibraryStore.keyFor(game);
    }
}
