package interface_adapter;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/** What the Openings view shows. The view listens for {@link #PROPERTY} changes. */
public class OpeningsViewModel {

    public static final String PROPERTY = "openings";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    private List<OpeningRow> rows = List.of();
    private String message = "";

    public List<OpeningRow> getRows() {
        return rows;
    }

    public String getMessage() {
        return message;
    }

    public void update(List<OpeningRow> newRows, String newMessage) {
        this.rows = List.copyOf(newRows);
        this.message = newMessage;
        // old value is null so listeners are notified even if the rows are equal to the last ones
        support.firePropertyChange(PROPERTY, null, this.rows);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}
