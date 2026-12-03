package app;

import data_access.LibraryStore;
import data_access.GameStore;
import data_access.GameImportSource;
import interface_adapter.ImportController;
import interface_adapter.ImportPresenter;
import use_case.ImportInteractor;
import use_case.DeleteInteractor;
import interface_adapter.DeleteController;
import interface_adapter.DeletePresenter;
import view.HomePage;
import view.LibraryController;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibraryController library = new LibraryController(new LibraryStore());
            GameStore gameStore = new GameStore();
            ImportController imports = new ImportController(
                    new ImportInteractor(new GameImportSource(), gameStore), new ImportPresenter());
            DeleteController deletes = new DeleteController(new DeleteInteractor(gameStore), new DeletePresenter());
            new HomePage(library, imports, deletes).setVisible(true);
        });
    }
}
