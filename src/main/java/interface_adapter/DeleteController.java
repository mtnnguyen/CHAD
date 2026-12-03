package interface_adapter;

import entity.GameSummary;
import use_case.DeleteInputBoundary;
import use_case.DeleteRequestModel;
import java.util.List;

public final class DeleteController {
    private final DeleteInputBoundary interactor;
    private final DeletePresenter presenter;

    public DeleteController(DeleteInputBoundary interactor, DeletePresenter presenter) {
        this.interactor = interactor;
        this.presenter = presenter;
    }

    public DeleteViewModel delete(List<GameSummary> games, GameSummary selected) {
        return presenter.present(interactor.execute(new DeleteRequestModel(games, selected)));
    }

    public DeleteViewModel deleteSelected(List<GameSummary> games, List<GameSummary> selected) {
        return presenter.present(interactor.execute(new DeleteRequestModel(games, selected)));
    }
}
