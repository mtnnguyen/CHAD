package use_case;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import entity.OpeningResult;
import entity.OpeningStatistics;

class OpeningAnalyzerTest {

    private static OpeningStatistics find(List<OpeningStatistics> rows, String name) {
        return rows.stream()
                .filter(row -> name.equals(row.getOpeningName()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing opening: " + name));
    }

    private static void check(OpeningStatistics row, int wins, int draws, int losses, double winRate) {
        assertEquals(wins, row.getWins());
        assertEquals(draws, row.getDraws());
        assertEquals(losses, row.getLosses());
        assertEquals(wins + draws + losses, row.getTotalGames());
        assertEquals(winRate, row.getWinRate(), 0.001);
    }

    @Test
    void groupsGamesByOpening() {
        List<OpeningStatistics> rows = OpeningAnalyzer.analyze(List.of(
                new OpeningResult("Italian Game", "Win"),
                new OpeningResult("Italian Game", "Loss"),
                new OpeningResult("Sicilian Defence", "Loss"),
                new OpeningResult("Italian Game", "Win"),
                new OpeningResult("Sicilian Defence", "Draw")));

        assertEquals(2, rows.size());
        check(find(rows, "Italian Game"), 2, 0, 1, 2.0 / 3 * 100);
        check(find(rows, "Sicilian Defence"), 0, 1, 1, 0.0);
    }

    @Test
    void emptyListGivesNoRows() {
        assertTrue(OpeningAnalyzer.analyze(List.of()).isEmpty());
    }

    @Test
    void rejectsUnknownResult() {
        assertThrows(IllegalArgumentException.class,
                () -> OpeningAnalyzer.analyze(List.of(new OpeningResult("Italian Game", "Other"))));
    }

    @Test
    void rejectsNullResult() {
        assertThrows(IllegalArgumentException.class,
                () -> OpeningAnalyzer.analyze(List.of(new OpeningResult("Italian Game", null))));
    }

    @Test
    void missingOpeningNamesShareOneUnknownRow() {
        List<OpeningStatistics> rows = OpeningAnalyzer.analyze(List.of(
                new OpeningResult(null, "Win"),
                new OpeningResult("   ", "Draw")));

        assertEquals(1, rows.size());
        check(find(rows, "Unknown"), 1, 1, 0, 50.0);
    }

    @Test
    void extraSpacesInNamesAreGroupedTogether() {
        List<OpeningStatistics> rows = OpeningAnalyzer.analyze(List.of(
                new OpeningResult("Italian Game", "Win"),
                new OpeningResult(" Italian Game ", "Loss"),
                new OpeningResult("Italian Game  ", "Draw")));

        assertEquals(1, rows.size());
        check(find(rows, "Italian Game"), 1, 1, 1, 100.0 / 3);
    }
}
