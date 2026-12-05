package app;

import data_access.GameImportSource;
import data_access.GameStore;
import data_access.LibraryStore;
import interface_adapter.DeleteController;
import interface_adapter.DeletePresenter;
import interface_adapter.ImportController;
import interface_adapter.ImportPresenter;
import interface_adapter.LibraryController;
import interface_adapter.LibraryPresenter;
import interface_adapter.LibraryViewModel;
import interface_adapter.OpeningsController;
import interface_adapter.OpeningsPresenter;
import interface_adapter.OpeningsViewModel;
import use_case.DeleteInteractor;
import use_case.ImportInteractor;
import use_case.LibraryInteractor;
import use_case.OpeningResultMapper;
import use_case.OpeningsInteractor;
import view.HomePage;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibraryViewModel libraryViewModel = new LibraryViewModel();
            LibraryController library = new LibraryController(
                    new LibraryInteractor(new LibraryStore(), new LibraryPresenter(libraryViewModel)));
            GameStore gameStore = new GameStore();
            ImportController imports = new ImportController(
                    new ImportInteractor(new GameImportSource(), gameStore), new ImportPresenter());
            DeleteController deletes = new DeleteController(new DeleteInteractor(gameStore), new DeletePresenter());
            OpeningsViewModel openingsViewModel = new OpeningsViewModel();
            OpeningsController openings = new OpeningsController(
                    new OpeningsInteractor(new OpeningResultMapper(), new OpeningsPresenter(openingsViewModel)));
            new HomePage(library, libraryViewModel, imports, deletes, openings, openingsViewModel).setVisible(true);
        });
    }
}