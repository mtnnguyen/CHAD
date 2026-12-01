package interface_adapter;

/** One table row, already formatted for display. */
public record OpeningRow(
        String opening,
        int games,
        int wins,
        int draws,
        int losses,
        String winRate,
        String note) {
}
