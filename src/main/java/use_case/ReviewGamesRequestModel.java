package use_case;

import entity.GameSummary;

import java.util.List;

/**
 * Input for the Review Games use case: the games to inspect, the player's username,
 * and whether to show only unreviewed games.
 */
public record ReviewGamesRequestModel(List<GameSummary> games, String username, boolean unreviewedOnly) {

    public ReviewGamesRequestModel {
        games = List.copyOf(games);
    }
}
