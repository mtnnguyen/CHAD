package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OpeningStatisticsTest {

    @Test
    void fewerThanFiveGamesIsASmallSample() {
        assertTrue(new OpeningStatistics("Italian Game", 2, 1, 1).isSmallSample());
        assertTrue(new OpeningStatistics("Italian Game", 0, 0, 0).isSmallSample());
    }

    @Test
    void fiveOrMoreGamesIsNotASmallSample() {
        assertFalse(new OpeningStatistics("Italian Game", 3, 1, 1).isSmallSample());
        assertFalse(new OpeningStatistics("Italian Game", 20, 5, 5).isSmallSample());
    }

    @Test
    void thresholdIsFive() {
        assertEquals(5, OpeningStatistics.SMALL_SAMPLE_THRESHOLD);
    }
}
