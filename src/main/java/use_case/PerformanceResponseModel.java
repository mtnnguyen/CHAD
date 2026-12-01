package use_case;

import entity.PerformanceStats;

public record PerformanceResponseModel(
        PerformanceStats stats
) {
}
