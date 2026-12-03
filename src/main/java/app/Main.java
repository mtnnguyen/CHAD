package app;

import data_access.LibraryStore;
import data_access.GameStore;
import data_access.GameImportSource;
import interface_adapter.ImportController;
import interface_adapter.ImportPresenter;
import interface_adapter.LibraryController;
import use_case.ImportInteractor;
import view.HomePage;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibraryController library = new LibraryController(new LibraryStore());
            ImportController imports = new ImportController(
                    new ImportInteractor(new GameImportSource(), new GameStore()), new ImportPresenter());
            new HomePage(library, imports).setVisible(true);
        });
    }
}
