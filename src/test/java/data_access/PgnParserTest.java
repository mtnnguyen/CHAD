package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class PgnParserTest {
    @Test
    void parsesAllBundledGames() throws Exception {
        try (InputStream sample = getClass().getResourceAsStream("/sample-games.pgn")) {
            assertNotNull(sample, "Bundled sample-games.pgn is missing from the test classpath");
            var games = PgnParser.parse(new String(sample.readAllBytes(), StandardCharsets.UTF_8));
            assertEquals(3, games.size());
            assertEquals("DemoPlayer", games.get(0).white());
            assertEquals("1/2-1/2", games.get(1).result());
        }
    }

    @Test
    void rejectsMalformedInput() {
        assertThrows(IllegalArgumentException.class, () -> PgnParser.parse("This isn't PGN"));
        assertThrows(IllegalArgumentException.class,
                () -> PgnParser.parse("[White \"Demo\"]\n\n1. e4"));
        assertThrows(IllegalArgumentException.class,
                () -> PgnParser.parse("[Result \"0-1\"]\n\n1. e4 1-0"));
    }

    @Test
    void allowsAnEmptyExport() {
        assertTrue(PgnParser.parse("\n").isEmpty());
    }
}
