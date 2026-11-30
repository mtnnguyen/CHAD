package data_access;

import entity.GameSummary;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;


public class GameStore {
    private final Path file = Path.of(
            System.getProperty("user.home"),
            ".chad",
            "games.pgn"
    );

    public void save(List<GameSummary> games) throws IOException {
        StringBuilder pgn = new StringBuilder();

        for (GameSummary game : games) {
            pgn.append(game.pgn());
            pgn.append("\n\n");
        }

        Files.createDirectories(file.getParent());
        Files.writeString(file, pgn.toString());
    }

    public List<GameSummary> load() throws IOException {
        if (!Files.exists(file)) {
            return List.of();
        }

        String pgn = Files.readString(file);
        return PgnParser.parse(pgn);
    }

}
