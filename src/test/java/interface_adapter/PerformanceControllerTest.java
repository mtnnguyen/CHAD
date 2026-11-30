package interface_adapter;

import entity.GameSummary;
import entity.PerformanceFilter;
import entity.TimeControlFilter;
import org.junit.jupiter.api.Test;
import use_case.PerformanceInputBoundary;
import use_case.PerformanceRequestModel;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PerformanceControllerTest {

    @Test
    void forwardsFiltersAndGamesToInteractor() {
        FakeInputBoundary fakeInput = new FakeInputBoundary();
        PerformanceController controller = new PerformanceController(fakeInput);

        List<GameSummary> games = List.of(
                new GameSummary(
                        "Adam", "Bob", "Blitz", "2026.11.29",
                        "1-0", "[TimeControl \"180+2\"]"
                )
        );

        controller.execute(
                games,
                "Adam",
                PerformanceFilter.WHITE,
                TimeControlFilter.BLITZ
        );

        assertNotNull(fakeInput.receivedRequest);
        assertEquals(games, fakeInput.receivedRequest.games());
        assertEquals("Adam", fakeInput.receivedRequest.username());
        assertEquals(
                PerformanceFilter.WHITE,
                fakeInput.receivedRequest.colourFilter()
        );
        assertEquals(
                TimeControlFilter.BLITZ,
                fakeInput.receivedRequest.timeFilter()
        );
    }

    private static class FakeInputBoundary implements PerformanceInputBoundary {

        private PerformanceRequestModel receivedRequest;

        @Override
        public void execute(PerformanceRequestModel request) {
            receivedRequest = request;
        }
    }
}
