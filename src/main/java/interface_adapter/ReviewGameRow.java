package interface_adapter;

import entity.GameSummary;

/** Display row for a single game in the Review Games table. */
public record ReviewGameRow(
        int index,
        GameSummary game,
        boolean reviewed,
        int eloLost,
        String white,
        String black,
        String result,
        String date,
        String event,
        String review) {
}
