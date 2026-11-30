package use_case;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.GameSummary;

/**
 * Tests for GameSearch.filter(games, query).
 */
class GameSearchTest {

    private GameSummary carlsenWhite;
    private GameSummary carlsenBlack;
    private GameSummary polgar;
    private GameSummary sparse;
    private List<GameSummary> games;

    @BeforeEach
    void setUp() {
        carlsenWhite = new GameSummary(
                "Magnus Carlsen", "Hikaru Nakamura", "World Blitz", "2024.12.30", "1-0", "pgn-1");
        carlsenBlack = new GameSummary(
                "Ian Nepomniachtchi", "Magnus Carlsen", "Candidates", "2024.04.15", "0-1", "pgn-2");
        polgar = new GameSummary(
                "Judit Polgar", "Boris Spassky", "Exhibition", "1993.02.01", "1/2-1/2", "pgn-3");
        // Some PGN files leave out tags, so fields can be null.
        sparse = new GameSummary(null, "Anonymous", null, null, null, "pgn-4");
        games = List.of(carlsenWhite, carlsenBlack, polgar, sparse);
    }

    // ---------- Blank queries ----------

    @Test
    void nullQueryReturnsEveryGame() {
        assertEquals(games, GameSearch.filter(games, null));
    }

    @Test
    void blankQueryReturnsEveryGame() {
        String[] blankQueries = {"", " ", "   ", "\t", "\n"};

        for (String query : blankQueries) {
            assertEquals(games, GameSearch.filter(games, query));
        }
    }

    @Test
    void blankQueryOnEmptyLibraryReturnsEmptyList() {
        assertTrue(GameSearch.filter(List.of(), null).isEmpty());
        assertTrue(GameSearch.filter(List.of(), "magnus").isEmpty());
    }

    // ---------- Matching ----------

    @Test
    void matchesWhitePlayer() {
        assertEquals(List.of(polgar), GameSearch.filter(games, "Judit Polgar"));
    }

    @Test
    void matchesBlackPlayer() {
        assertEquals(List.of(carlsenBlack), GameSearch.filter(games, "Nepomniachtchi"));
    }

    @Test
    void matchesEvent() {
        assertEquals(List.of(polgar), GameSearch.filter(games, "Exhibition"));
    }

    @Test
    void matchesDate() {
        assertEquals(List.of(carlsenWhite, carlsenBlack), GameSearch.filter(games, "2024"));
    }

    @Test
    void matchesResult() {
        assertEquals(List.of(polgar), GameSearch.filter(games, "1/2-1/2"));
    }

    @Test
    void matchesPartOfAWord() {
        assertEquals(List.of(carlsenWhite, carlsenBlack), GameSearch.filter(games, "arls"));
    }

    @Test
    void ignoresUpperCaseAndLowerCase() {
        assertEquals(List.of(carlsenWhite, carlsenBlack), GameSearch.filter(games, "MAGNUS"));
    }

    @Test
    void ignoresSpacesAroundTheQuery() {
        assertEquals(List.of(polgar), GameSearch.filter(games, "   polgar\t"));
    }

    @Test
    void findsGamesWhereTheTextIsInAnyField() {
        // "carlsen" is White in one game and Black in another.
        assertEquals(List.of(carlsenWhite, carlsenBlack), GameSearch.filter(games, "carlsen"));
    }

    @Test
    void keepsTheOriginalOrderOfTheGames() {
        List<GameSummary> reversed = List.of(polgar, sparse, carlsenBlack, carlsenWhite);

        assertEquals(List.of(carlsenBlack, carlsenWhite), GameSearch.filter(reversed, "magnus"));
    }

    @Test
    void returnsAnEmptyListWhenNothingMatches() {
        assertTrue(GameSearch.filter(games, "Kasparov").isEmpty());
    }

    // ---------- Null fields and result independence ----------

    @Test
    void nullFieldsAreSkipped() {
        assertEquals(List.of(sparse), GameSearch.filter(games, "anonymous"));
    }

    @Test
    void searchingForTheWordNullFindsNothing() {
        // A missing field is not the same as the text "null".
        assertTrue(GameSearch.filter(games, "null").isEmpty());
    }

    @Test
    void returnedListIsSeparateFromTheInput() {
        List<GameSummary> matches = GameSearch.filter(games, "polgar");

        matches.clear();

        assertEquals(4, games.size());
    }
}
