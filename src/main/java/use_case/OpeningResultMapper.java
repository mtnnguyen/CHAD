package use_case;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import entity.GameSummary;
import entity.OpeningResult;
import entity.PerformanceStats;

/**
 * Turns imported games into {@link OpeningResult}s from one player's point of view.
 *
 * <p>Win/Draw/Loss is decided by {@link PerformanceCalculator}, so the openings view and the
 * performance dashboard can never disagree about who won. Unfinished games, games with a
 * malformed result and games the user did not play are skipped.</p>
 *
 * <p>The opening is the PGN {@code Opening} tag, then the {@code ECO} tag, then "Unknown".
 * A blank value or "?" counts as missing, so an opening name is never invented.</p>
 */
public class OpeningResultMapper {

    public static final String UNKNOWN = "Unknown";

    private static final Pattern OPENING_TAG =
            Pattern.compile("^\\[Opening\\s+\"(.*)\"\\]\\s*$", Pattern.MULTILINE);
    private static final Pattern ECO_TAG =
            Pattern.compile("^\\[ECO\\s+\"(.*)\"\\]\\s*$", Pattern.MULTILINE);

    private final PerformanceCalculator calculator;

    public OpeningResultMapper() {
        this(new PerformanceCalculator());
    }

    public OpeningResultMapper(PerformanceCalculator calculator) {
        this.calculator = calculator;
    }

    /** Returns one result per finished game the user played; empty if the username is blank. */
    public List<OpeningResult> map(List<GameSummary> games, String username) {
        List<OpeningResult> results = new ArrayList<>();
        if (username == null || username.isBlank()) {
            return results;
        }
        String player = username.strip();
        for (GameSummary game : games) {
            String outcome = outcomeFor(game, player);
            if (outcome != null) {
                results.add(new OpeningResult(openingNameOf(game), outcome));
            }
        }
        return results;
    }

    /** "Win", "Draw", "Loss", or null when the game does not count for this player. */
    private String outcomeFor(GameSummary game, String player) {
        PerformanceStats stats;
        try {
            stats = calculator.calculate(List.of(game), player);
        }
        catch (IllegalArgumentException ex) {
            return null;
        }
        if (stats.wins() == 1) {
            return "Win";
        }
        if (stats.draws() == 1) {
            return "Draw";
        }
        if (stats.losses() == 1) {
            return "Loss";
        }
        return null;
    }

    /** The Opening tag if present, otherwise the ECO code, otherwise "Unknown". */
    static String openingNameOf(GameSummary game) {
        String pgn = game.pgn();
        if (pgn == null) {
            return UNKNOWN;
        }
        for (Pattern tag : new Pattern[] {OPENING_TAG, ECO_TAG}) {
            Matcher matcher = tag.matcher(pgn);
            if (matcher.find() && isKnown(matcher.group(1))) {
                return matcher.group(1).strip();
            }
        }
        return UNKNOWN;
    }

    private static boolean isKnown(String value) {
        return value != null && !value.isBlank() && !"?".equals(value.strip());
    }
}
