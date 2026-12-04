package app;

import data_access.GameImportSource;
import data_access.GameStore;
import data_access.LibraryStore;
import interface_adapter.DeleteController;
import interface_adapter.DeletePresenter;
import interface_adapter.ImportController;
import interface_adapter.ImportPresenter;
import interface_adapter.LibraryController;
import interface_adapter.OpeningsController;
import interface_adapter.OpeningsPresenter;
import interface_adapter.OpeningsViewModel;
import interface_adapter.ReviewGamesController;
import interface_adapter.ReviewGamesPresenter;
import interface_adapter.ReviewGamesViewModel;
import use_case.DeleteInteractor;
import use_case.ImportInteractor;
import use_case.OpeningResultMapper;
import use_case.OpeningsInteractor;
import use_case.ReviewGamesInteractor;
import view.HomePage;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibraryStore libraryStore = new LibraryStore();
            LibraryController library = new LibraryController(libraryStore);
            GameStore gameStore = new GameStore();
            ImportController imports = new ImportController(
                    new ImportInteractor(new GameImportSource(), gameStore), new ImportPresenter());
            DeleteController deletes = new DeleteController(new DeleteInteractor(gameStore), new DeletePresenter());
            OpeningsViewModel openingsViewModel = new OpeningsViewModel();
            OpeningsController openings = new OpeningsController(
                    new OpeningsInteractor(new OpeningResultMapper(), new OpeningsPresenter(openingsViewModel)));
            ReviewGamesViewModel reviewGamesViewModel = new ReviewGamesViewModel();
            ReviewGamesController reviewGames = new ReviewGamesController(
                    new ReviewGamesInteractor(libraryStore, new ReviewGamesPresenter(reviewGamesViewModel)));
            new HomePage(library, imports, deletes, openings, openingsViewModel,
                    reviewGames, reviewGamesViewModel).setVisible(true);
        });
    }
}
