package app;

import data_access.LibraryStore;
import view.HomePage;
import view.LibraryController;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibraryController library = new LibraryController(new LibraryStore());
            new HomePage(library).setVisible(true);
        });
    }
}
