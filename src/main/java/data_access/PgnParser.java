package data_access;

import entity.GameSummary;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Minimal PGN reader: splits a file into games and reads the header tags. Moves are kept as raw text for now. */
public final class PgnParser {

    private static final Pattern TAG = Pattern.compile("^\\[(\\w+)\\s+\"((?:\\\\.|[^\"\\\\])*)\"\\]\\s*$");
    private static final Pattern RESULT = Pattern.compile("(?:^|\\s)(1-0|0-1|1/2-1/2|\\*)$");

    private PgnParser() {
    }

    public static List<GameSummary> parse(String text) {
        List<GameSummary> games = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean sawMoves = false;

        for (String line : text.replaceFirst("^\\uFEFF", "").split("\\R")) {
            boolean isTag = line.stripLeading().startsWith("[");
            // A tag line after movetext means a new game has started.
            if (isTag && sawMoves) {
                addGame(games, current.toString());
                current.setLength(0);
                sawMoves = false;
            }
            if (!isTag && !line.isBlank()) {
                sawMoves = true;
            }
            current.append(line).append('\n');
        }
        addGame(games, current.toString());
        return games;
    }

    private static void addGame(List<GameSummary> games, String pgn) {
        if (pgn.isBlank()) {
            return;
        }
        Map<String, String> tags = new HashMap<>();
        StringBuilder moves = new StringBuilder();
        for (String line : pgn.split("\\R")) {
            Matcher m = TAG.matcher(line.strip());
            if (m.matches()) {
                tags.put(m.group(1), m.group(2));
            }
            else if (line.stripLeading().startsWith("[")) {
                throw malformed(games.size() + 1, "invalid header tag");
            }
            else {
                moves.append(line).append('\n');
            }
        }
        String moveText = moves.toString().replaceAll("(?m)^%.*$|(?s:\\{[^}]*\\})|;[^\\r\\n]*", " ").strip();
        Matcher result = RESULT.matcher(moveText);
        if (tags.isEmpty() || !result.find()) {
            throw malformed(games.size() + 1, "expected header tags and a game result at the end of the moves");
        }
        String headerResult = tags.get("Result");
        if (headerResult != null && !headerResult.equals(result.group(1))) {
            throw malformed(games.size() + 1, "header result differs from the result after the moves");
        }
        games.add(new GameSummary(
                tags.getOrDefault("White", "?"),
                tags.getOrDefault("Black", "?"),
                tags.getOrDefault("Event", "?"),
                tags.getOrDefault("Date", "?"),
                tags.getOrDefault("Result", result.group(1)),
                parseRatingDiff(tags.get("WhiteRatingDiff")),
                parseRatingDiff(tags.get("BlackRatingDiff")),
                pgn.strip()));
    }

    private static IllegalArgumentException malformed(int gameNumber, String reason) {
        return new IllegalArgumentException("Malformed PGN in game " + gameNumber + ": " + reason + ".");
    }

    private static Integer parseRatingDiff(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(value.strip());
        }
        catch (NumberFormatException ex) {
            return null;
        }
    }
}
