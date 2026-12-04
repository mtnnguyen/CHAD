package use_case;

import java.util.List;

import entity.GameSummary;

/**
 * Plain results of a library search. Turning them into table rows is the presenter's job.
 *
 * @param games the games that matched, in their original order
 * @param bookmarkedCount how many games in the whole library are bookmarked, matching or not
 */
public record LibraryGamesResponseModel(List<Entry> games, int bookmarkedCount) {

    public LibraryGamesResponseModel {
        games = List.copyOf(games);
    }

    /** A matching game with its saved bookmark and note. */
    public record Entry(GameSummary game, boolean bookmarked, String note) {
    }
}
