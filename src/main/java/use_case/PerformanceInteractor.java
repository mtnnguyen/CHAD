package use_case;

import entity.PerformanceStats;

public class PerformanceInteractor implements PerformanceInputBoundary {

    private final PerformanceCalculator calculator;
    private final PerformanceOutputBoundary outputBoundary;

    public PerformanceInteractor(
            PerformanceCalculator calculator,
            PerformanceOutputBoundary outputBoundary
    ) {
        this.calculator = calculator;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public void execute(PerformanceRequestModel request) {
        PerformanceStats stats = calculator.calculate(
                request.games(),
                request.username(),
                request.colourFilter(),
                request.timeFilter()
        );

        PerformanceResponseModel response =
                new PerformanceResponseModel(stats);

        outputBoundary.present(response);
    }
}
