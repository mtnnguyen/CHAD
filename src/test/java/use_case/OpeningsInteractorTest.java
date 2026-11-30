package use_case;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import entity.GameSummary;
import entity.OpeningStatistics;

class OpeningsInteractorTest {

    /** A fake presenter that just remembers what it was given. */
    private static class CapturingOutput implements OpeningsOutputBoundary {
        private OpeningsResponseModel response;

        @Override
        public void present(OpeningsResponseModel response) {
            this.response = response;
        }
    }

    private static GameSummary game(String white, String black, String result, String opening) {
        String pgn = "[White \"" + white + "\"]\n[Black \"" + black + "\"]\n[Result \"" + result + "\"]\n"
                + (opening == null ? "" : "[Opening \"" + opening + "\"]\n") + "\n1. e4 " + result + "\n";
        return new GameSummary(white, black, "?", "?", result, pgn);
    }

    private static OpeningsResponseModel run(List<GameSummary> games, String username) {
        CapturingOutput output = new CapturingOutput();
        new OpeningsInteractor(new OpeningResultMapper(), output)
                .execute(new OpeningsRequestModel(games, username));
        return output.response;
    }

    @Test
    void groupsByOpeningAndSortsMostPlayedFirst() {
        List<GameSummary> games = List.of(
                game("martin", "x", "1-0", "Sicilian Defence"),
                game("martin", "x", "1-0", "Italian Game"),
                game("x", "martin", "1-0", "Italian Game"),
                game("martin", "x", "1/2-1/2", "Italian Game"));

        OpeningsResponseModel response = run(games, "martin");

        assertEquals(4, response.gamesAnalyzed());
        assertEquals(2, response.openings().size());
        OpeningStatistics first = response.openings().get(0);
        assertEquals("Italian Game", first.getOpeningName());
        assertEquals(1, first.getWins());
        assertEquals(1, first.getDraws());
        assertEquals(1, first.getLosses());
        assertEquals("Sicilian Defence", response.openings().get(1).getOpeningName());
    }

    @Test
    void equalCountsAreSortedAlphabetically() {
        List<GameSummary> games = List.of(
                game("martin", "x", "1-0", "Sicilian Defence"),
                game("martin", "x", "1-0", "Italian Game"));

        OpeningsResponseModel response = run(games, "martin");

        assertEquals("Italian Game", response.openings().get(0).getOpeningName());
        assertEquals("Sicilian Defence", response.openings().get(1).getOpeningName());
    }

    @Test
    void missingOpeningNamesAreGroupedAsUnknown() {
        OpeningsResponseModel response = run(List.of(game("martin", "x", "1-0", null)), "martin");
        assertEquals("Unknown", response.openings().get(0).getOpeningName());
    }

    @Test
    void unknownUsernameGivesAnEmptyResponse() {
        OpeningsResponseModel response = run(List.of(game("martin", "x", "1-0", "Italian Game")), "nobody");
        assertTrue(response.openings().isEmpty());
        assertEquals(0, response.gamesAnalyzed());
    }

    @Test
    void noGamesGivesAnEmptyResponse() {
        OpeningsResponseModel response = run(new ArrayList<>(), "martin");
        assertTrue(response.openings().isEmpty());
    }
}
