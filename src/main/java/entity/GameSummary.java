package entity;


public record GameSummary(
        String white,
        String black,
        String event,
        String date,
        String result,
        Integer whiteRatingDiff,
        Integer blackRatingDiff,
        String pgn) {

    public GameSummary(
            String white,
            String black,
            String event,
            String date,
            String result,
            String pgn) {
        this(white, black, event, date, result, null, null, pgn);
    }
}
