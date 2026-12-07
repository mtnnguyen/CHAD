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
import interface_adapter.PerformanceController;
import interface_adapter.PerformancePresenter;
import interface_adapter.PerformanceViewModel;
import interface_adapter.ReviewGamesController;
import interface_adapter.ReviewGamesPresenter;
import interface_adapter.ReviewGamesViewModel;

import use_case.DeleteInteractor;
import use_case.ImportInteractor;
import use_case.LibraryInteractor;
import use_case.OpeningResultMapper;
import use_case.OpeningsInteractor;
import use_case.PerformanceCalculator;
import use_case.PerformanceInteractor;
import use_case.ReviewGamesInteractor;

import view.HomePage;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            // Library
            LibraryStore libraryStore = new LibraryStore();
            LibraryViewModel libraryViewModel = new LibraryViewModel();
            LibraryController library = new LibraryController(
                    new LibraryInteractor(
                            libraryStore,
                            new LibraryPresenter(libraryViewModel)
                    )
            );

            // Import
            GameStore gameStore = new GameStore();

            ImportController imports = new ImportController(
                    new ImportInteractor(
                            new GameImportSource(),
                            gameStore
                    ),
                    new ImportPresenter()
            );

            // Delete
            DeleteController deletes = new DeleteController(
                    new DeleteInteractor(gameStore),
                    new DeletePresenter()
            );

            // Openings
            OpeningsViewModel openingsViewModel =
                    new OpeningsViewModel();

            OpeningsController openings = new OpeningsController(
                    new OpeningsInteractor(
                            new OpeningResultMapper(),
                            new OpeningsPresenter(openingsViewModel)
                    )
            );

            // Review Games
            ReviewGamesViewModel reviewGamesViewModel =
                    new ReviewGamesViewModel();

            ReviewGamesController reviewGames =
                    new ReviewGamesController(
                            new ReviewGamesInteractor(
                                    libraryStore,
                                    new ReviewGamesPresenter(reviewGamesViewModel)
                            )
                    );

            // Performance Dashboard
            PerformanceViewModel performanceViewModel =
                    new PerformanceViewModel();

            PerformancePresenter performancePresenter =
                    new PerformancePresenter(performanceViewModel);

            PerformanceInteractor performanceInteractor =
                    new PerformanceInteractor(
                            new PerformanceCalculator(),
                            performancePresenter
                    );

            PerformanceController performanceController =
                    new PerformanceController(performanceInteractor);

            // Create and display the application
            new HomePage(
                    library,
                    libraryViewModel,
                    imports,
                    deletes,
                    openings,
                    openingsViewModel,
                    reviewGames,
                    reviewGamesViewModel,
                    performanceController,
                    performanceViewModel
            ).setVisible(true);
        });
    }
}
