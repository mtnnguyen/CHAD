package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import org.junit.jupiter.api.Test;

class ImportLiChessTest {
    @Test
    void keepsUsernameInOnePathSegmentAndBoundsTheExport() {
        var request = ImportLiChess.requestFor("a/b?c d");
        assertEquals("/api/games/user/a%2Fb%3Fc%20d", request.uri().getRawPath());
        assertEquals("max=100&opening=true", request.uri().getRawQuery());
        assertThrows(IllegalArgumentException.class, () -> ImportLiChess.requestFor(null));
    }

    @Test
    void parsesSuccessfulPgnResponse() throws IOException {
        assertEquals(1, ImportLiChess.parseResponse(200, "[Result \"1-0\"]\n\n1. e4 1-0").size());
        assertThrows(IllegalArgumentException.class, () -> ImportLiChess.parseResponse(200, "<html>"));
    }

    @Test
    void distinguishesUnknownUserFromServiceFailure() {
        assertTrue(assertThrows(IOException.class, () -> ImportLiChess.parseResponse(404, ""))
                .getMessage().contains("username"));
        assertTrue(assertThrows(IOException.class, () -> ImportLiChess.parseResponse(503, ""))
                .getMessage().contains("503"));
    }
}
