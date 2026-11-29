package view;

import entity.GameSummary;

/**
 * A game shown in the library table, plus its bookmark, reviewed status, and note.
 */
public record GameRow(GameSummary game, boolean bookmarked, boolean reviewed, String note) {
}
