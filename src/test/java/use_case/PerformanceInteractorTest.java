package use_case;

import entity.GameSummary;
import entity.PerformanceFilter;
import entity.PerformanceStats;
import entity.TimeControlFilter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PerformanceInteractorTest {

    @Test
    void calculatesWhiteBlitzPerformance() {
        PerformanceCalculator calculator = new PerformanceCalculator();
        FakeOutputBoundary output = new FakeOutputBoundary();

        PerformanceInteractor interactor =
                new PerformanceInteractor(calculator, output);

        List<GameSummary> games = List.of(
                new GameSummary(
                        "Adam", "Bob", "Blitz", "2026.11.29",
                        "1-0", "[TimeControl \"180+2\"]"
                ),
                new GameSummary(
                        "Charlie", "Adam", "Blitz", "2026.11.29",
                        "0-1", "[TimeControl \"180+2\"]"
                ),
                new GameSummary(
                        "Adam", "David", "Rapid", "2026.11.29",
                        "1/2-1/2", "[TimeControl \"600+0\"]"
                )
        );

        PerformanceRequestModel request = new PerformanceRequestModel(
                games,
                "Adam",
                PerformanceFilter.WHITE,
                TimeControlFilter.BLITZ
        );

        interactor.execute(request);

        assertNotNull(output.response);
        assertEquals(
                new PerformanceStats(1, 1, 0, 0),
                output.response.stats()
        );
    }

    // TEST 2: Empty dataset
    @Test
    void handlesEmptyGameList() {
        FakeOutputBoundary output = new FakeOutputBoundary();

        PerformanceInteractor interactor = new PerformanceInteractor(
                new PerformanceCalculator(),
                output
        );

        PerformanceRequestModel request = new PerformanceRequestModel(
                List.of(),
                "Adam",
                PerformanceFilter.ALL,
                TimeControlFilter.ALL
        );

        interactor.execute(request);

        assertNotNull(output.response);
        assertEquals(
                new PerformanceStats(0, 0, 0, 0),
                output.response.stats()
        );
    }

    // TEST 3: Invalid game result
    @Test
    void rejectsInvalidGameResult() {
        FakeOutputBoundary output = new FakeOutputBoundary();

        PerformanceInteractor interactor = new PerformanceInteractor(
                new PerformanceCalculator(),
                output
        );

        GameSummary invalidGame = new GameSummary(
                "Adam", "Bob", "Blitz", "2026.11.29",
                "invalid", "[TimeControl \"180+2\"]"
        );

        PerformanceRequestModel request = new PerformanceRequestModel(
                List.of(invalidGame),
                "Adam",
                PerformanceFilter.ALL,
                TimeControlFilter.ALL
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> interactor.execute(request)
        );

        assertEquals("Invalid game result: invalid", exception.getMessage());
    }

    private static class FakeOutputBoundary
            implements PerformanceOutputBoundary {

        private PerformanceResponseModel response;

        @Override
        public void present(PerformanceResponseModel response) {
            this.response = response;
        }
    }
}
