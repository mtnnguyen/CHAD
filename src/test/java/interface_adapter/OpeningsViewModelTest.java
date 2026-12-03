package interface_adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class OpeningsViewModelTest {

    private final OpeningsViewModel viewModel = new OpeningsViewModel();
    private final OpeningRow italian = new OpeningRow("Italian Game", 6, 4, 1, 1, "66.7%", "");

    @Test
    void startsEmpty() {
        assertTrue(viewModel.getRows().isEmpty());
        assertEquals("", viewModel.getMessage());
    }

    @Test
    void updateStoresRowsAndMessage() {
        viewModel.update(List.of(italian), "hello");

        assertEquals(List.of(italian), viewModel.getRows());
        assertEquals("hello", viewModel.getMessage());
    }

    @Test
    void listenersFireEvenWhenRowsAreTheSame() {
        int[] notifications = {0};
        String[] property = {null};
        viewModel.addPropertyChangeListener(event -> {
            notifications[0]++;
            property[0] = event.getPropertyName();
        });

        viewModel.update(List.of(italian), "");
        viewModel.update(List.of(italian), "");

        assertEquals(2, notifications[0]);
        assertEquals(OpeningsViewModel.PROPERTY, property[0]);
    }

    @Test
    void removedListenerStopsFiring() {
        int[] notifications = {0};
        PropertyChangeListener listener = event -> notifications[0]++;
        viewModel.addPropertyChangeListener(listener);
        viewModel.update(List.of(italian), "");

        viewModel.removePropertyChangeListener(listener);
        viewModel.update(List.of(italian), "");

        assertEquals(1, notifications[0]);
    }

    @Test
    void rowsAreCopied() {
        List<OpeningRow> rows = new ArrayList<>(List.of(italian));
        viewModel.update(rows, "");
        rows.clear();

        assertEquals(List.of(italian), viewModel.getRows());
        assertThrows(UnsupportedOperationException.class, () -> viewModel.getRows().add(italian));
    }
}
