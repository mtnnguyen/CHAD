package use_case;

import java.util.List;

import entity.GameSummary;

/**
 * Input for the library search: the games to look through, the search text and whether to keep
 * only bookmarked games.
 */
public record LibrarySearchRequestModel(List<GameSummary> games, String query, boolean bookmarkedOnly) {

    public LibrarySearchRequestModel {
        games = List.copyOf(games);
    }
}
