package interface_adapter;

import entity.PerformanceStats;
import org.junit.jupiter.api.Test;
import use_case.PerformanceResponseModel;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PerformancePresenterTest {

    @Test
    void presenterUpdatesViewModel() {
        PerformanceViewModel viewModel = new PerformanceViewModel();
        PerformancePresenter presenter = new PerformancePresenter(viewModel);

        PerformanceStats expected = new PerformanceStats(10, 6, 2, 2);
        PerformanceResponseModel response = new PerformanceResponseModel(expected);

        presenter.present(response);

        assertEquals(expected, viewModel.getStats());
    }

    @Test
    void viewModelNotifiesListenersWhenStatsChange() {
        PerformanceViewModel viewModel = new PerformanceViewModel();

        PerformanceStats expected = new PerformanceStats(5, 3, 1, 1);
        java.util.concurrent.atomic.AtomicInteger notificationCount =
                new java.util.concurrent.atomic.AtomicInteger();

        viewModel.addPropertyChangeListener(event -> {
            assertEquals("stats", event.getPropertyName());
            assertEquals(expected, event.getNewValue());
            notificationCount.incrementAndGet();
        });

        viewModel.setStats(expected);

        assertEquals(expected, viewModel.getStats());
        assertEquals(1, notificationCount.get());
    }
}
