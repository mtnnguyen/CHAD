package use_case;

/** A game's saved review state: whether it is marked as reviewed and its review text. */
public record LibraryReviewResponseModel(boolean reviewed, String review) {
}
