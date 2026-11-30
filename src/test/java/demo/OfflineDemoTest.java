package demo;

import entity.GameSummary;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class OfflineDemoTest {
    @Test
    void importsBundledPgnWithoutNetwork() throws Exception {
        List<GameSummary> games = OfflineDemo.loadGames();
        assertEquals(5, games.size());
        GameSummary first = games.get(0);
        assertEquals("Adam", first.white());
        assertEquals("Bob", first.black());
        assertEquals("Demo Blitz", first.event());
        assertEquals("2026.11.01", first.date());
        assertEquals("1-0", first.result());
        assertEquals(8, first.whiteRatingDiff());
        assertEquals(-8, first.blackRatingDiff());
        assertTrue(first.pgn().contains("[TimeControl \"180+2\"]"));
        assertTrue(first.pgn().contains("1. e4 e5"));
        assertEquals("*", games.get(4).result());
        assertNull(games.get(4).whiteRatingDiff());
        assertNull(games.get(4).blackRatingDiff());
    }
}
