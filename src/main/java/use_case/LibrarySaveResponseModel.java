package use_case;

/**
 * Outcome of a bookmark, note or review change.
 *
 * @param saved true if the change was written to the library file
 * @param error the reason it was not saved, or an empty string if it was
 */
public record LibrarySaveResponseModel(boolean saved, String error) {
}
