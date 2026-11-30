package use_case;

import entity.GameSummary;

import java.io.IOException;

/**
 * Persistence port for the library's bookmarks and notes.
 * The data access layer provides the implementation.
 */
public interface LibraryGateway {

    boolean isBookmarked(GameSummary game);

    String noteFor(GameSummary game);

    void setBookmarked(GameSummary game, boolean bookmarked) throws IOException;

    void setNote(GameSummary game, String note) throws IOException;

    /** A message to show if the saved library could not be read. */
    String loadWarning();
}
