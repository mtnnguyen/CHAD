package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import entity.GameSummary;

/**
 * Tests for LibraryStore.
 */
class LibraryStoreTest {

    @TempDir
    Path tempDir;

    private Path libraryFile;
    private LibraryStore store;

    @BeforeEach
    void setUp() {
        libraryFile = tempDir.resolve("library.properties");
        store = new LibraryStore(libraryFile);
    }

    private static GameSummary makeGame(String pgn) {
        return new GameSummary("White Player", "Black Player", "Test Event", "2024.01.01", "1-0", pgn);
    }

    // ---------- Initial state ----------

    @Test
    void missingFileStartsEmpty() {
        assertFalse(store.isBookmarked(makeGame("1. e4")));
        assertEquals("", store.noteFor(makeGame("1. e4")));
        assertEquals("", store.loadWarning());
    }

    @Test
    void readingStateDoesNotCreateTheFile() {
        store.isBookmarked(makeGame("1. e4"));
        store.noteFor(makeGame("1. e4"));

        assertFalse(Files.exists(libraryFile));
    }

    @Test
    void validFileLoadsWithoutAWarning() throws IOException {
        store.setBookmarked(makeGame("1. e4"), true);

        LibraryStore reloaded = new LibraryStore(libraryFile);

        assertEquals("", reloaded.loadWarning());
    }

    // ---------- Bookmarks ----------

    @Test
    void bookmarkIsSavedAndReloaded() throws IOException {
        GameSummary summary = makeGame("1. e4 e5");

        store.setBookmarked(summary, true);

        assertTrue(store.isBookmarked(summary));
        assertTrue(new LibraryStore(libraryFile).isBookmarked(summary));
    }

    @Test
    void unbookmarkingRemovesTheSavedFlag() throws IOException {
        GameSummary summary = makeGame("1. e4 e5");
        store.setBookmarked(summary, true);

        store.setBookmarked(summary, false);

        assertFalse(store.isBookmarked(summary));
        assertFalse(new LibraryStore(libraryFile).isBookmarked(summary));
    }

    @Test
    void unbookmarkingAGameThatWasNeverBookmarkedIsHarmless() throws IOException {
        GameSummary summary = makeGame("1. e4 e5");

        store.setBookmarked(summary, false);

        assertFalse(store.isBookmarked(summary));
    }

    @Test
    void bookmarksAreSeparateForEachGame() throws IOException {
        GameSummary first = makeGame("1. e4 e5");
        GameSummary second = makeGame("1. d4 d5");

        store.setBookmarked(first, true);

        assertTrue(store.isBookmarked(first));
        assertFalse(store.isBookmarked(second));
    }

    // ---------- Notes ----------

    @Test
    void noteIsTrimmedSavedAndReloaded() throws IOException {
        GameSummary summary = makeGame("1. e4 e5");

        store.setNote(summary, "  Sharp line to remember  ");

        assertEquals("Sharp line to remember", store.noteFor(summary));
        assertEquals("Sharp line to remember", new LibraryStore(libraryFile).noteFor(summary));
    }

    @Test
    void blankNoteRemovesTheSavedNote() throws IOException {
        GameSummary summary = makeGame("1. e4 e5");
        store.setNote(summary, "something");

        store.setNote(summary, "   \n\t ");

        assertEquals("", store.noteFor(summary));
        assertEquals("", new LibraryStore(libraryFile).noteFor(summary));
    }

    @Test
    void nullNoteRemovesTheSavedNote() throws IOException {
        GameSummary summary = makeGame("1. e4 e5");
        store.setNote(summary, "something");

        store.setNote(summary, null);

        assertEquals("", store.noteFor(summary));
    }

    @Test
    void multilineNotesAreSaved() throws IOException {
        GameSummary summary = makeGame("1. e4 e5");
        String note = "Line one\nLine two\nLine three";

        store.setNote(summary, note);

        assertEquals(note, new LibraryStore(libraryFile).noteFor(summary));
    }

    @Test
    void unicodeNotesAreSaved() throws IOException {
        GameSummary summary = makeGame("1. e4 e5");
        String note = "Naïve idea ✓ – try ...Nf6";

        store.setNote(summary, note);

        assertEquals(note, new LibraryStore(libraryFile).noteFor(summary));
    }

    @Test
    void removingANoteKeepsTheBookmark() throws IOException {
        GameSummary summary = makeGame("1. e4 e5");
        store.setBookmarked(summary, true);
        store.setNote(summary, "remember this");

        store.setNote(summary, "");

        LibraryStore reloaded = new LibraryStore(libraryFile);

        assertTrue(reloaded.isBookmarked(summary));
        assertEquals("", reloaded.noteFor(summary));
    }

    @Test
    void notesAreSeparateForEachGame() throws IOException {
        GameSummary first = makeGame("1. e4 e5");
        GameSummary second = makeGame("1. d4 d5");

        store.setNote(first, "first note");
        store.setNote(second, "second note");

        assertEquals("first note", store.noteFor(first));
        assertEquals("second note", store.noteFor(second));
    }

    // ---------- Game identity ----------

    @Test
    void samePgnWithDifferentSpacesSharesBookmarkAndNote() throws IOException {
        GameSummary original = makeGame("1. e4 e5\n2. Nf3 Nc6");
        GameSummary reimported = makeGame("  1.  e4\te5   2. Nf3 Nc6  ");

        store.setBookmarked(original, true);
        store.setNote(original, "shared");

        assertTrue(store.isBookmarked(reimported));
        assertEquals("shared", store.noteFor(reimported));
    }

    @Test
    void samePgnWithDifferentTagsSharesState() throws IOException {
        GameSummary original = makeGame("1. e4 e5");
        GameSummary sameGameDifferentTags = new GameSummary(
                "Someone Else", "Another Player", "Other Event", "1999.09.09", "0-1", "1. e4 e5");

        store.setBookmarked(original, true);

        assertTrue(store.isBookmarked(sameGameDifferentTags));
    }

    @Test
    void differentPgnsDoNotShareState() throws IOException {
        GameSummary first = makeGame("1. e4 e5");
        GameSummary second = makeGame("1. e4 c5");

        store.setBookmarked(first, true);
        store.setNote(first, "only the first");

        assertFalse(store.isBookmarked(second));
        assertEquals("", store.noteFor(second));
    }

    // ---------- File handling ----------

    @Test
    void saveCreatesMissingFolders() throws IOException {
        Path nested = tempDir.resolve("nested/deeper/library.properties");
        LibraryStore nestedStore = new LibraryStore(nested);

        nestedStore.setBookmarked(makeGame("1. e4"), true);

        assertTrue(Files.exists(nested));
        assertTrue(new LibraryStore(nested).isBookmarked(makeGame("1. e4")));
    }

    @Test
    void saveLeavesNoTemporaryFilesBehind() throws IOException {
        store.setBookmarked(makeGame("1. e4"), true);

        try (Stream<Path> files = Files.list(tempDir)) {
            assertEquals(List.of(libraryFile), files.toList());
        }
    }

    @Test
    void malformedFileShowsAWarningAndStillWorks() throws IOException {
        // In a properties file, a backslash followed by u starts a unicode
        // escape, so "uZZZZ" is invalid.
        String badFile = "broken=" + "\\" + "uZZZZ";
        Files.writeString(libraryFile, badFile);

        LibraryStore broken = new LibraryStore(libraryFile);

        assertFalse(broken.loadWarning().isEmpty());
        assertTrue(broken.loadWarning().startsWith("Could not read saved notes"));

        // Saving again replaces the bad file, so the store recovers.
        broken.setBookmarked(makeGame("1. e4"), true);

        assertTrue(new LibraryStore(libraryFile).isBookmarked(makeGame("1. e4")));
    }

    @Test
    void unreadableFileShowsAWarning() throws IOException {
        // A folder cannot be read as a properties file.
        Path folder = tempDir.resolve("library-as-folder");
        Files.createDirectory(folder);

        LibraryStore broken = new LibraryStore(folder);

        assertFalse(broken.loadWarning().isEmpty());
    }

    // ---------- Default file location ----------

    @Test
    void systemPropertyChoosesTheFile() {
        String original = System.getProperty("chad.library.file");
        try {
            Path custom = tempDir.resolve("custom.properties");
            System.setProperty("chad.library.file", custom.toString());

            assertEquals(custom, LibraryStore.defaultFile());
        }
        finally {
            // Put the old value back so other tests are not affected.
            restoreProperty(original);
        }
    }

    @Test
    void blankSystemPropertyUsesTheHomeFolder() {
        String original = System.getProperty("chad.library.file");
        try {
            System.setProperty("chad.library.file", "   ");

            assertEquals(
                    Path.of(System.getProperty("user.home"), ".chad", "library.properties"),
                    LibraryStore.defaultFile());
        }
        finally {
            restoreProperty(original);
        }
    }

    @Test
    void defaultConstructorUsesTheSystemProperty() throws IOException {
        String original = System.getProperty("chad.library.file");
        try {
            Path custom = tempDir.resolve("from-property.properties");
            System.setProperty("chad.library.file", custom.toString());

            LibraryStore fromDefaultConstructor = new LibraryStore();
            fromDefaultConstructor.setBookmarked(makeGame("1. e4"), true);

            assertTrue(Files.exists(custom));
            assertTrue(new LibraryStore(custom).isBookmarked(makeGame("1. e4")));
        }
        finally {
            restoreProperty(original);
        }
    }

    private static void restoreProperty(String original) {
        if (original == null) {
            System.clearProperty("chad.library.file");
        }
        else {
            System.setProperty("chad.library.file", original);
        }
    }
}
