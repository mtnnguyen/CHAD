package app;

import data_access.LibraryStore;
import data_access.GameStore;
import data_access.GameImportSource;
import interface_adapter.ImportController;
import interface_adapter.ImportPresenter;
import interface_adapter.OpeningsController;
import interface_adapter.OpeningsPresenter;
import interface_adapter.OpeningsViewModel;
import use_case.ImportInteractor;
import use_case.OpeningResultMapper;
import use_case.OpeningsInteractor;
import view.HomePage;
import view.LibraryController;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibraryController library = new LibraryController(new LibraryStore());
            ImportController imports = new ImportController(
                    new ImportInteractor(new GameImportSource(), new GameStore()), new ImportPresenter());
            OpeningsViewModel openingsViewModel = new OpeningsViewModel();
            OpeningsController openings = new OpeningsController(
                    new OpeningsInteractor(new OpeningResultMapper(), new OpeningsPresenter(openingsViewModel)));
            new HomePage(library, imports, openings, openingsViewModel).setVisible(true);
        });
    }
}
