package view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import data_access.PgnParser;
import entity.GameSummary;

class HomePageImportTest {
    @Test
    void skipsDuplicatesInTheBatchAndAcrossImports() {
        String pgn = "[Result \"1-0\"]\n\n1. e4 1-0";
        var incoming = PgnParser.parse(pgn);
        var sameGame = PgnParser.parse(pgn.replace("1. e4", "1.   e4"));
        List<GameSummary> loaded = new ArrayList<>();
        assertEquals(1, HomePage.appendNewGames(loaded, List.of(incoming.get(0), sameGame.get(0))));
        assertEquals(0, HomePage.appendNewGames(loaded, incoming));
        assertEquals(incoming, loaded);
    }
}
