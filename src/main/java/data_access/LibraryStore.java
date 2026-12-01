package data_access;

import entity.GameSummary;
import use_case.LibraryGateway;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Properties;

/**
 * Saves and loads bookmarks and notes. This is the only class that knows
 * about the library file.
 * Games are matched by a hash of their PGN, so saved data reattaches when
 * the same game is imported again.
 */
public final class LibraryStore implements LibraryGateway {

    private static final String BOOKMARK_SUFFIX = ".bookmarked";
    private static final String REVIEWED_SUFFIX = ".reviewed";
    private static final String REVIEW_SUFFIX = ".review";
    private static final String NOTE_SUFFIX = ".note";

    private final Path file;
    private final Properties properties = new Properties();
    private String loadWarning = "";

    public LibraryStore() {
        this(defaultFile());
    }

    public LibraryStore(Path file) {
        this.file = file;
        load();
    }

    /** The default library file, or the file set with -Dchad.library.file=... */
    public static Path defaultFile() {
        String override = System.getProperty("chad.library.file");
        if (override != null && !override.isBlank()) {
            return Path.of(override);
        }
        return Path.of(System.getProperty("user.home"), ".chad", "library.properties");
    }

    @Override
    public boolean isBookmarked(GameSummary game) {
        return Boolean.parseBoolean(properties.getProperty(keyFor(game) + BOOKMARK_SUFFIX, "false"));
    }

    @Override
    public boolean isReviewed(GameSummary game) {
        return Boolean.parseBoolean(properties.getProperty(keyFor(game) + REVIEWED_SUFFIX, "false"));
    }

    @Override
    public String reviewFor(GameSummary game) {
        return properties.getProperty(keyFor(game) + REVIEW_SUFFIX, "");
    }

    @Override
    public String noteFor(GameSummary game) {
        return properties.getProperty(keyFor(game) + NOTE_SUFFIX, "");
    }

    @Override
    public void setBookmarked(GameSummary game, boolean bookmarked) throws IOException {
        String key = keyFor(game) + BOOKMARK_SUFFIX;
        if (bookmarked) {
            properties.setProperty(key, "true");
        }
        else {
            properties.remove(key);
        }
        save();
    }

    @Override
    public void setReviewed(GameSummary game, boolean reviewed) throws IOException {
        String key = keyFor(game) + REVIEWED_SUFFIX;
        if (reviewed) {
            properties.setProperty(key, "true");
        }
        else {
            properties.remove(key);
        }
        save();
    }

    @Override
    public void setReview(GameSummary game, String review) throws IOException {
        String key = keyFor(game) + REVIEW_SUFFIX;
        String cleaned = review == null ? "" : review.strip();
        if (cleaned.isEmpty()) {
            properties.remove(key);
        }
        else {
            properties.setProperty(key, cleaned);
        }
        save();
    }

    @Override
    public void setNote(GameSummary game, String note) throws IOException {
        String key = keyFor(game) + NOTE_SUFFIX;
        String cleaned = note == null ? "" : note.strip();
        if (cleaned.isEmpty()) {
            properties.remove(key);
        }
        else {
            properties.setProperty(key, cleaned);
        }
        save();
    }

    /** A message to show if an existing library file could not be read. */
    @Override
    public String loadWarning() {
        return loadWarning;
    }

    /**
     * Writes to a temporary file and then moves it into place, so a crash
     * cannot leave a half-written library behind.
     */
    private void save() throws IOException {
        Path target = file.toAbsolutePath();
        Path parent = target.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path temp = parent == null
                ? Files.createTempFile("chad-library", ".tmp")
                : Files.createTempFile(parent, "chad-library", ".tmp");
        try {
            try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                properties.store(writer, "CHAD bookmarks and notes");
            }
            try {
                Files.move(temp, target,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            }
            catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            Files.deleteIfExists(temp);
        }
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        catch (IOException | IllegalArgumentException ex) {
            loadWarning = "Could not read saved notes (" + ex.getMessage() + ").";
        }
    }

    /**
     * Creates a stable ID for a game from its PGN.
     * Whitespace is normalised first so line-ending changes do not break the ID.
     */
    public static String keyFor(GameSummary game) {
        String normalisedPgn = game.pgn().replaceAll("\\s+", " ").strip();
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(normalisedPgn.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        }
        catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }
}
