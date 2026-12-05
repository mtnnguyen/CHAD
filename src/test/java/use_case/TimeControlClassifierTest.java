package use_case;

import entity.GameSummary;
import entity.TimeControlFilter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimeControlClassifierTest {

    private final TimeControlClassifier classifier =
            new TimeControlClassifier();

    private GameSummary game(String pgn) {
        return new GameSummary(
                "Adam",
                "Bob",
                "Rated game",
                "2026.12.04",
                "1-0",
                pgn
        );
    }

    private GameSummary gameWithTimeControl(String timeControl) {
        return game("[TimeControl \"" + timeControl + "\"]");
    }

    @Test
    void recognizesBlitzGame() {
        GameSummary game = gameWithTimeControl("180+2");

        assertTrue(classifier.matches(game, TimeControlFilter.BLITZ));
        assertFalse(classifier.matches(game, TimeControlFilter.RAPID));
    }

    @Test
    void recognizesRapidGame() {
        GameSummary game = gameWithTimeControl("600+0");

        assertTrue(classifier.matches(game, TimeControlFilter.RAPID));
        assertFalse(classifier.matches(game, TimeControlFilter.BLITZ));
    }

    @Test
    void includesLowerBlitzBoundary() {
        GameSummary game = gameWithTimeControl("180+0");

        assertTrue(classifier.matches(game, TimeControlFilter.BLITZ));
    }

    @Test
    void excludesBelowBlitzBoundary() {
        GameSummary game = gameWithTimeControl("179+0");

        assertFalse(classifier.matches(game, TimeControlFilter.BLITZ));
        assertFalse(classifier.matches(game, TimeControlFilter.RAPID));
    }

    @Test
    void includesLowerRapidBoundary() {
        GameSummary game = gameWithTimeControl("480+0");

        assertTrue(classifier.matches(game, TimeControlFilter.RAPID));
        assertFalse(classifier.matches(game, TimeControlFilter.BLITZ));
    }

    @Test
    void excludesUpperRapidBoundary() {
        GameSummary game = gameWithTimeControl("1500+0");

        assertFalse(classifier.matches(game, TimeControlFilter.RAPID));
        assertFalse(classifier.matches(game, TimeControlFilter.BLITZ));
    }

    @Test
    void recognizesUpperBlitzBoundary() {
        GameSummary game = gameWithTimeControl("479+0");

        assertTrue(classifier.matches(game, TimeControlFilter.BLITZ));
    }

    @Test
    void incrementCanChangeBlitzIntoRapid() {
        // 300 + 40 * 5 = 500 seconds.
        GameSummary game = gameWithTimeControl("300+5");

        assertTrue(classifier.matches(game, TimeControlFilter.RAPID));
        assertFalse(classifier.matches(game, TimeControlFilter.BLITZ));
    }

    @Test
    void incrementCanChangeBulletIntoBlitz() {
        // 120 + 40 * 2 = 200 seconds.
        GameSummary game = gameWithTimeControl("120+2");

        assertTrue(classifier.matches(game, TimeControlFilter.BLITZ));
    }

    @Test
    void acceptsTimeControlWithoutIncrement() {
        GameSummary game = gameWithTimeControl("300");

        assertTrue(classifier.matches(game, TimeControlFilter.BLITZ));
        assertFalse(classifier.matches(game, TimeControlFilter.RAPID));
    }

    @Test
    void allFilterAcceptsAnyTimeControl() {
        GameSummary game = gameWithTimeControl("60+0");

        assertTrue(classifier.matches(game, TimeControlFilter.ALL));
    }

    @Test
    void allFilterAcceptsMissingTimeControl() {
        GameSummary game = game("[Event \"Test\"]");

        assertTrue(classifier.matches(game, TimeControlFilter.ALL));
    }

    @Test
    void rejectsMissingTimeControlTag() {
        GameSummary game = game("[Event \"Test\"]");

        assertFalse(classifier.matches(game, TimeControlFilter.BLITZ));
        assertFalse(classifier.matches(game, TimeControlFilter.RAPID));
    }

    @Test
    void rejectsNullPgn() {
        GameSummary game = game(null);

        assertFalse(classifier.matches(game, TimeControlFilter.BLITZ));
        assertFalse(classifier.matches(game, TimeControlFilter.RAPID));
    }

    @Test
    void rejectsMalformedTimeControl() {
        GameSummary game = gameWithTimeControl("abc+2");

        assertFalse(classifier.matches(game, TimeControlFilter.BLITZ));
        assertFalse(classifier.matches(game, TimeControlFilter.RAPID));
    }

    @Test
    void rejectsNegativeTimeControl() {
        GameSummary game = gameWithTimeControl("-180+2");

        assertFalse(classifier.matches(game, TimeControlFilter.BLITZ));
        assertFalse(classifier.matches(game, TimeControlFilter.RAPID));
    }

    @Test
    void rejectsOverflowingIncrement() {
        GameSummary game =
                gameWithTimeControl("300+9223372036854775807");

        assertFalse(classifier.matches(game, TimeControlFilter.BLITZ));
        assertFalse(classifier.matches(game, TimeControlFilter.RAPID));
    }

    @Test
    void rejectsNumberBeyondLongRange() {
        GameSummary game =
                gameWithTimeControl("999999999999999999999999999999+0");

        assertFalse(classifier.matches(game, TimeControlFilter.BLITZ));
        assertFalse(classifier.matches(game, TimeControlFilter.RAPID));
    }

    @Test
    void findsTagInMultilinePgn() {
        GameSummary game = game(
                "[Event \"Rated game\"]\n"
                        + "[White \"Adam\"]\n"
                        + "[TimeControl \"180+2\"]\n"
                        + "[Black \"Bob\"]\n"
        );

        assertTrue(classifier.matches(game, TimeControlFilter.BLITZ));
    }
}
