public record GameSummary(
        String white,
        String black,
        String event,
        String date,
        String result,
        Integer whiteRatingDiff,
        Integer blackRatingDiff,
        String pgn) {
}