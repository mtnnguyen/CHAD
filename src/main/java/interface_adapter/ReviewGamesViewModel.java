package interface_adapter;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/** What the Review Games view shows. The view listens for property changes. */
public class ReviewGamesViewModel {

    public static final String PROPERTY = "reviewGames";
    public static final String ERROR_PROPERTY = "reviewGamesError";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    private String username = "";
    private List<ReviewGameRow> rows = List.of();
    private int totalGames = 0;
    private boolean unreviewedOnly = false;
    private String message = "";
    private String errorMessage = "";

    public String getUsername() {
        return username;
    }

    public List<ReviewGameRow> getRows() {
        return rows;
    }

    public int getTotalGames() {
        return totalGames;
    }

    public boolean isUnreviewedOnly() {
        return unreviewedOnly;
    }

    public String getMessage() {
        return message;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void update(
            String newUsername,
            List<ReviewGameRow> newRows,
            int newTotalGames,
            boolean newUnreviewedOnly,
            String newMessage) {
        this.username = newUsername;
        this.rows = List.copyOf(newRows);
        this.totalGames = newTotalGames;
        this.unreviewedOnly = newUnreviewedOnly;
        this.message = newMessage;
        // old value is null so listeners are notified even if the rows are equal to the last ones
        support.firePropertyChange(PROPERTY, null, this.rows);
    }

    public void updateError(String newErrorMessage) {
        this.errorMessage = newErrorMessage;
        support.firePropertyChange(ERROR_PROPERTY, null, this.errorMessage);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}
