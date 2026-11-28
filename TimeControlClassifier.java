import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TimeControlClassifier {

    private static final Pattern TIME_CONTROL = Pattern.compile(
            "(?m)^\\s*\\[TimeControl\\s+\"(\\d+)(?:\\+(\\d+))?\"\\]\\s*$"
    );

    public boolean matches(GameSummary game, TimeControlFilter filter) {
        if (filter == TimeControlFilter.ALL) {
            return true;
        }

        Matcher matcher = TIME_CONTROL.matcher(game.pgn());

        if (!matcher.find()) {
            return false;
        }

        try {
            long initialSeconds = Long.parseLong(matcher.group(1));
            long increment = matcher.group(2) == null
                    ? 0
                    : Long.parseLong(matcher.group(2));

            if (increment > (Long.MAX_VALUE - initialSeconds) / 40) {
                return false;
            }

            long estimatedDuration = initialSeconds + 40 * increment;

            if (filter == TimeControlFilter.BLITZ) {
                return estimatedDuration >= 180
                        && estimatedDuration < 480;
            }

            if (filter == TimeControlFilter.RAPID) {
                return estimatedDuration >= 480
                        && estimatedDuration < 1500;
            }

            return false;

        } catch (NumberFormatException ex) {
            return false;
        }
    }
}
