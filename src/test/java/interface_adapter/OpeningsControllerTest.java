package interface_adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import entity.GameSummary;
import use_case.OpeningsRequestModel;

class OpeningsControllerTest {

    private OpeningsRequestModel received;
    private final OpeningsController controller = new OpeningsController(request -> received = request);

    @Test
    void passesGamesAndUsernameToInteractor() {
        List<GameSummary> games = List.of(
                new GameSummary("martin", "x", "?", "?", "1-0", "1. e4 1-0"));

        controller.execute(games, "martin");

        assertEquals(games, received.games());
        assertEquals("martin", received.username());
    }

    @Test
    void passesEmptyGameList() {
        controller.execute(List.of(), "martin");

        assertEquals(List.of(), received.games());
        assertEquals("martin", received.username());
    }
}
