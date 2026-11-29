package use_case;

import entity.GameSummary;
import entity.PerformanceFilter;
import entity.PerformanceStats;
import entity.TimeControlFilter;

import java.util.List;

public class PerformanceCalculator {

    private final TimeControlClassifier timeControlClassifier =
            new TimeControlClassifier();

    public PerformanceStats calculate(
            List<GameSummary> games,
            String username
    ) {
        return calculate(
                games, username,
                PerformanceFilter.ALL,
                TimeControlFilter.ALL
        );
    }

    public PerformanceStats calculate(
            List<GameSummary> games,
            String username,
            PerformanceFilter filter
    ) {
        return calculate(
                games, username,
                filter,
                TimeControlFilter.ALL
        );
    }

    public PerformanceStats calculate(
            List<GameSummary> games,
            String username,
            PerformanceFilter colourFilter,
            TimeControlFilter timeFilter
    ) {
        int wins = 0;
        int draws = 0;
        int losses = 0;

        for (GameSummary game : games) {
            boolean isWhite =
                    game.white().equalsIgnoreCase(username);
            boolean isBlack =
                    game.black().equalsIgnoreCase(username);

            if (!isWhite && !isBlack) {
                continue;
            }

            if (colourFilter == PerformanceFilter.WHITE && !isWhite) {
                continue;
            }

            if (colourFilter == PerformanceFilter.BLACK && !isBlack) {
                continue;
            }

            if (!timeControlClassifier.matches(game, timeFilter)) {
                continue;
            }

            String result = game.result();

            if ("*".equals(result)) {
                continue;
            }

            if (!"1-0".equals(result)
                    && !"0-1".equals(result)
                    && !"1/2-1/2".equals(result)) {
                throw new IllegalArgumentException(
                        "Invalid game result: " + result
                );
            }

            if ("1/2-1/2".equals(result)) {
                draws++;
            } else if ("1-0".equals(result)) {
                if (isWhite) {
                    wins++;
                } else {
                    losses++;
                }
            } else if ("0-1".equals(result)) {
                if (isBlack) {
                    wins++;
                } else {
                    losses++;
                }
            }
        }

        return new PerformanceStats(
                wins + draws + losses,
                wins,
                draws,
                losses
        );
    }
}
