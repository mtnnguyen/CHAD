
package interface_adapter;

import use_case.PerformanceOutputBoundary;
import use_case.PerformanceResponseModel;

public class PerformancePresenter implements PerformanceOutputBoundary {

    private final PerformanceViewModel viewModel;

    public PerformancePresenter(PerformanceViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void present(PerformanceResponseModel response) {
        viewModel.setStats(response.stats());
    }
}
