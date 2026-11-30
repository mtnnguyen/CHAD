package use_case;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import entity.GameSummary;
import entity.OpeningResult;

class OpeningResultMapperTest {

    private final OpeningResultMapper mapper = new OpeningResultMapper();

    private static GameSummary game(String white, String black, String result, String opening, String eco) {
        StringBuilder pgn = new StringBuilder();
        pgn.append("[White \"").append(white).append("\"]\n");
        pgn.append("[Black \"").append(black).append("\"]\n");
        pgn.append("[Result \"").append(result).append("\"]\n");
        if (eco != null) {
            pgn.append("[ECO \"").append(eco).append("\"]\n");
        }
        if (opening != null) {
            pgn.append("[Opening \"").append(opening).append("\"]\n");
        }
        pgn.append("\n1. e4 e5 ").append(result).append('\n');
        return new GameSummary(white, black, "?", "?", result, pgn.toString());
    }

    @Test
    void whiteWinIsAWin() {
        List<OpeningResult> results = mapper.map(List.of(game("martin", "x", "1-0", "Italian Game", "C50")), "martin");
        assertEquals(List.of(new OpeningResult("Italian Game", "Win")), results);
    }

    @Test
    void blackLossIsALoss() {
        List<OpeningResult> results = mapper.map(
            List.of(game("x", "martin", "1-0", "Sicilian Defence", "B20")), "martin");
        assertEquals(List.of(new OpeningResult("Sicilian Defence", "Loss")), results);
    }

    @Test
    void drawIsADrawForBothColours() {
        List<OpeningResult> results = mapper.map(List.of(
                game("martin", "x", "1/2-1/2", "French Defence", "C00"),
                game("x", "martin", "1/2-1/2", "French Defence", "C00")), "martin");
        assertEquals(2, results.size());
        assertEquals("Draw", results.get(0).result());
        assertEquals("Draw", results.get(1).result());
    }

    @Test
    void usernameMatchIgnoresCaseAndSurroundingSpaces() {
        List<OpeningResult> results = mapper.map(
            List.of(game("x", "MARTIN", "0-1", "Italian Game", "C50")), "  martin ");
        assertEquals(List.of(new OpeningResult("Italian Game", "Win")), results);
    }

    @Test
    void unfinishedGamesAndGamesTheUserDidNotPlayAreSkipped() {
        List<OpeningResult> results = mapper.map(List.of(
                game("martin", "x", "*", "French Defence", "C00"),
                game("someone", "else", "1-0", "Ruy Lopez", "C60")), "martin");
        assertTrue(results.isEmpty());
    }

    @Test
    void openingFallsBackToEcoThenUnknown() {
        List<OpeningResult> results = mapper.map(List.of(
                game("martin", "x", "1-0", null, "D02"),
                game("martin", "x", "1-0", "?", null),
                game("martin", "x", "1-0", "   ", "?")), "martin");
        assertEquals("D02", results.get(0).openingName());
        assertEquals("Unknown", results.get(1).openingName());
        assertEquals("Unknown", results.get(2).openingName());
    }

    @Test
    void tagsWithWindowsLineEndingsAreStillRead() {
        GameSummary crlf = new GameSummary("martin", "x", "?", "?", "1-0",
                "[White \"martin\"]\r\n[Black \"x\"]\r\n[Result \"1-0\"]\r\n"
                + "[Opening \"Italian Game\"]\r\n\r\n1. e4 1-0\r\n");
        assertEquals(List.of(new OpeningResult("Italian Game", "Win")), mapper.map(
            List.of(crlf), "martin"));
    }

    @Test
    void malformedResultIsSkippedInsteadOfCrashing() {
        List<OpeningResult> results = mapper.map(List.of(game("martin", "x", "abc", "Italian Game", "C50")), "martin");
        assertTrue(results.isEmpty());
    }

    @Test
    void blankOrMissingUsernameGivesNoResults() {
        List<GameSummary> games = List.of(game("martin", "x", "1-0", "Italian Game", "C50"));
        assertTrue(mapper.map(games, null).isEmpty());
        assertTrue(mapper.map(games, "  ").isEmpty());
        assertTrue(mapper.map(List.of(), "martin").isEmpty());
    }
}
