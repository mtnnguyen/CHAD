package use_case;

import entity.GameSummary;
import entity.TimeControlFilter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TimeControlClassifier {

    private static final long BLITZ_MIN_SECONDS = 180;
    private static final long RAPID_MIN_SECONDS = 480;
    private static final long CLASSICAL_MIN_SECONDS = 1500;
    private static final long ESTIMATED_MOVES = 40;

    private static final Pattern TIME_CONTROL = Pattern.compile(
            "(?m)^\\s*\\[TimeControl\\s+\"(\\d+)(?:\\+(\\d+))?\"\\]\\s*$"
    );

    public boolean matches(GameSummary game, TimeControlFilter filter) {
        if (filter == TimeControlFilter.ALL) {
            return true;
        }

        String pgn = game.pgn();

        if (pgn == null) {
            return false;
        }

        Matcher matcher = TIME_CONTROL.matcher(pgn);

        if (!matcher.find()) {
            return false;
        }

        try {
            long initialSeconds = Long.parseLong(matcher.group(1));
            long increment = matcher.group(2) == null
                    ? 0
                    : Long.parseLong(matcher.group(2));

            if (increment > (Long.MAX_VALUE - initialSeconds) / ESTIMATED_MOVES) {
                return false;
            }

            long estimatedDuration =
                    initialSeconds + ESTIMATED_MOVES * increment;

            if (filter == TimeControlFilter.BLITZ) {
                return estimatedDuration >= BLITZ_MIN_SECONDS
                        && estimatedDuration < RAPID_MIN_SECONDS;
            }

            if (filter == TimeControlFilter.RAPID) {
                return estimatedDuration >= RAPID_MIN_SECONDS
                        && estimatedDuration < CLASSICAL_MIN_SECONDS;
            }

            return false;

        } catch (NumberFormatException ex) {
            return false;
        }
    }
}
