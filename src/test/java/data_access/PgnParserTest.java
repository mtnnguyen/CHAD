package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.GameSummary;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class PgnParserTest {
    @Test
    void parsesAllBundledGames() throws Exception {
        try (InputStream sample = getClass().getResourceAsStream("/sample-games.pgn")) {
            assertNotNull(sample, "Bundled sample-games.pgn is missing from the test classpath");
            var games = PgnParser.parse(new String(sample.readAllBytes(), StandardCharsets.UTF_8));
            assertEquals(3, games.size());
            assertEquals("DemoPlayer", games.get(0).white());
            assertEquals("1/2-1/2", games.get(1).result());
        }
    }

    @Test
    void rejectsMalformedInput() {
        assertThrows(IllegalArgumentException.class, () -> PgnParser.parse("This isn't PGN"));
        assertThrows(IllegalArgumentException.class,
                () -> PgnParser.parse("[White \"Demo\"]\n\n1. e4"));
        assertThrows(IllegalArgumentException.class,
                () -> PgnParser.parse("[Result \"0-1\"]\n\n1. e4 1-0"));
    }

    @Test
    void allowsAnEmptyExport() {
        assertTrue(PgnParser.parse("\n").isEmpty());
    }

    @Test
    void readsMultipleGamesAndPreservesMovesAcrossLineEndings() {
        String first = "[White \"Adam\"]\n[Black \"Bob\"]\n[Event \"Blitz\"]\n"
                + "[Date \"2026.11.01\"]\n[Result \"1-0\"]\n"
                + "[WhiteRatingDiff \"+8\"]\n[BlackRatingDiff \"-8\"]\n\n1. e4 e5 1-0";
        for (String newline : new String[]{"\n", "\r\n"}) {
            List<GameSummary> games = PgnParser.parse((first + "\n\n[White \"Eve\"]\n\n*")
                    .replace("\n", newline));
            assertEquals(2, games.size());
            assertEquals(new GameSummary("Adam", "Bob", "Blitz", "2026.11.01", "1-0", 8, -8, first),
                    games.get(0));
            assertEquals("Eve", games.get(1).white());
        }
    }

    @Test
    void defaultsMissingHeadersAndIgnoresInvalidRatingDiffs() {
        GameSummary game = PgnParser.parse("[WhiteRatingDiff \"oops\"]\n"
                + "[BlackRatingDiff \"999999999999\"]\n\n*").get(0);
        assertEquals("?", game.white());
        assertEquals("?", game.black());
        assertEquals("?", game.event());
        assertEquals("?", game.date());
        assertEquals("*", game.result());
        assertNull(game.whiteRatingDiff());
        assertNull(game.blackRatingDiff());
        assertTrue(PgnParser.parse(" \n\r\n").isEmpty());
    }
}
