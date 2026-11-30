package use_case;

import java.util.List;

import entity.OpeningStatistics;

/**
 * Plain results of the Openings use case. Formatting (percent text, labels) is the presenter's job.
 *
 * @param openings one entry per opening, most-played first
 * @param gamesAnalyzed how many finished games were counted across all openings
 */
public record OpeningsResponseModel(List<OpeningStatistics> openings, int gamesAnalyzed) {

    public OpeningsResponseModel {
        openings = List.copyOf(openings);
    }
}
