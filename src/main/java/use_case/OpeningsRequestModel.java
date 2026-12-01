package use_case;

import java.util.List;

import entity.GameSummary;

/** Input for the Openings use case: the games to look at and whose results to analyse. */
public record OpeningsRequestModel(List<GameSummary> games, String username) {

    public OpeningsRequestModel {
        games = List.copyOf(games);
    }
}
